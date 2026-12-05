package com.plovdev.pornviewer.system.network;

import com.plovdev.pornviewer.core.events.GlobalEventManager;
import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.system.events.InternetChangedEvent;
import com.plovdev.pornviewer.system.exceptions.CallbackRegistrationException;
import com.plovdev.pornviewer.system.exceptions.NativeInitializingException;
import com.plovdev.pornviewer.system.exceptions.NativeSystemException;
import com.plovdev.pornviewer.system.utils.NativeLibraryUnpacker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.plovdev.pornviewer.system.utils.NativeUtils.*;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BOOLEAN;

public final class NetworkManager {
    private static final Logger log = LoggerFactory.getLogger(NetworkManager.class);
    private static final Path NETWORK_LIB = NativeLibraryUnpacker.unpackLib("network");
    private static final SymbolLookup NETWORK_LOOKUP = SymbolLookup.libraryLookup(NETWORK_LIB, ARENA);

    private static final MethodHandle NET_INIT = findFunction("net_monitor_init", NETWORK_LOOKUP, FunctionDescriptor.of(JAVA_BOOLEAN));
    private static final MethodHandle NET_REGISTER = findFunction("net_monitor_register_listener", NETWORK_LOOKUP, FunctionDescriptor.ofVoid(ADDRESS));
    private static final MethodHandle NET_CLEANUP = findFunction("net_monitor_cleanup", NETWORK_LOOKUP, FunctionDescriptor.ofVoid());

    private static final MethodHandle STUB_HANDLE = findJavaFunction(MethodHandles.lookup(), "onNetworkChanged", NetworkManager.class, MethodType.methodType(void.class, boolean.class));
    private static final MemorySegment STUB_CALLBACK = LINKER.upcallStub(STUB_HANDLE, FunctionDescriptor.ofVoid(JAVA_BOOLEAN), ARENA);

    private static final AtomicBoolean IS_INITED = new AtomicBoolean(false);
    private static final AtomicReference<Boolean> LAST_STATUS = new AtomicReference<>(null);

    private NetworkManager() {
        throw new UnsupportedOperationException();
    }

    public synchronized static void init() {
        if (!IS_INITED.get()) {
            try {
                boolean isInited = (boolean) NET_INIT.invokeExact();
                if (isInited) {
                    log.info("Network manager has been inited");
                    register();
                    IS_INITED.set(true);
                } else {
                    throw new NativeInitializingException("Unable to initialize network manager");
                }
            } catch (NativeInitializingException e) {
                throw e;
            } catch (Throwable e) {
                throw new NativeSystemException("Error init and register network manager", e);
            }
        }
    }

    private static void register() {
        try {
            NET_REGISTER.invokeExact(STUB_CALLBACK);
        } catch (Throwable e) {
            log.error("Error register: ", e);
            throw new CallbackRegistrationException("Unable register network manager callback");
        }
    }

    public synchronized static void cleanup() {
        if (IS_INITED.compareAndSet(true, false)) {
            try {
                LAST_STATUS.set(null);
                NET_CLEANUP.invokeExact();
            } catch (Throwable e) {
                log.error("Error cleanup: ", e);
            }
        }
    }

    @SuppressWarnings("unused")
    private static void onNetworkChanged(boolean hasInterface) {
        Globals.executeVirtual(() -> {
            boolean hasInternet = hasInterface;

            if (hasInternet) {
                hasInternet = InternetConnectionChecker.pingInternet();
            }

            Boolean prevStatus = LAST_STATUS.getAndSet(hasInternet);
            if (prevStatus != null && prevStatus == hasInternet) {
                return;
            }
            log.info("Has network interface: {}", hasInternet);
            GlobalEventManager.broadcastEvent(new InternetChangedEvent(hasInternet));
        });
    }
}