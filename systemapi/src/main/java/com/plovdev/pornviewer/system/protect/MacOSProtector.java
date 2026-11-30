package com.plovdev.pornviewer.system.protect;

import com.plovdev.pornviewer.core.utils.Globals;
import com.plovdev.pornviewer.system.exceptions.NativeResultException;
import com.plovdev.pornviewer.system.exceptions.NativeSystemException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.VarHandle;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static com.plovdev.pornviewer.system.utils.NativeUtils.createVarHandle;
import static com.plovdev.pornviewer.system.utils.NativeUtils.findFunction;
import static java.lang.foreign.MemoryLayout.paddingLayout;
import static java.lang.foreign.MemorySegment.NULL;
import static java.lang.foreign.ValueLayout.*;

public final class MacOSProtector {
    private static final ScheduledExecutorService CHECKING_EXECUTOR = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().name("macos-app-protector").factory());

    private static final MethodHandle PTRACE = findFunction("ptrace", FunctionDescriptor.of(JAVA_INT, JAVA_INT, JAVA_INT, ADDRESS, JAVA_INT));
    private static final StructLayout KINFO_PROC = MemoryLayout.structLayout(
            paddingLayout(16),
            ADDRESS, ADDRESS,
            JAVA_INT.withName("p_flag"), JAVA_BYTE,
            paddingLayout(3),
            JAVA_INT, JAVA_INT,
            ADDRESS, ADDRESS, JAVA_INT, JAVA_INT,
            paddingLayout(4),
            paddingLayout(256),
            paddingLayout(320)
    );
    private static final VarHandle P_FLAG = createVarHandle(KINFO_PROC, "p_flag");
    private static final MethodHandle SYSCTL = findFunction("sysctl", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, ADDRESS, ADDRESS, JAVA_LONG));

    private static final StructLayout RLIMIT = MemoryLayout.structLayout(JAVA_LONG.withName("rlim_cur"), JAVA_LONG.withName("rlim_max"));
    private static final VarHandle LIMIT_CUR = createVarHandle(RLIMIT, "rlim_cur");
    private static final VarHandle LIMIT_MAX = createVarHandle(RLIMIT, "rlim_max");
    private static final MethodHandle SETR_LIMIT = findFunction("setrlimit", FunctionDescriptor.of(JAVA_INT, JAVA_INT, ADDRESS));
    private static final int DENY_ATTACH = (1 << 5) - 1;
    private static final Logger log = LoggerFactory.getLogger(MacOSProtector.class);

    private MacOSProtector() {
        throw new UnsupportedOperationException();
    }

    static {
        Globals.addShutdownHook(() -> {
            CHECKING_EXECUTOR.shutdownNow();
            CHECKING_EXECUTOR.close();
        });
    }

    static void enableProtection() {
        log.info("Enabling macos app protection");
        ptrace();
        setrLimit();
        CHECKING_EXECUTOR.scheduleAtFixedRate(() -> {
            log.trace("Checking debugger....");
            boolean isDebugged = checkIsDebuggerEnabled();
            if (isDebugged) {
                log.error("Application has been debugging");
                Runtime.getRuntime().halt(45);
            } else {
                ptrace();
            }

        }, 30, 30, TimeUnit.SECONDS);
    }

    private static void ptrace() {
        try {
            int result = (int) PTRACE.invokeExact(DENY_ATTACH, 0, NULL, 0);
            if (result != 0) {
                throw new NativeResultException("P_TRACE error", result);
            }
        } catch (NativeResultException e) {
            throw e;
        } catch (Throwable e) {
            throw new NativeSystemException("Unable init macOS protection system", e);
        }
    }

    private static void setrLimit() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment rlimit = arena.allocate(RLIMIT);
            LIMIT_CUR.set(rlimit, 0L, 0L);
            LIMIT_MAX.set(rlimit, 0L, 0L);
            int result = (int) SETR_LIMIT.invokeExact(4, rlimit);
            if (result != 0) {
                throw new NativeResultException("Unable setup rlimit", result);
            }
        } catch (NativeResultException e) {
            throw e;
        } catch (Throwable e) {
            throw new NativeSystemException("Unable to set rlimit", e);
        }
    }

    private static boolean checkIsDebuggerEnabled() {
        try (Arena arena = Arena.ofConfined()) {
            int pid = (int) ProcessHandle.current().pid();
            MemorySegment nameSegment = arena.allocateFrom(JAVA_INT, 1, 14, 1, pid);

            long oldpSize = KINFO_PROC.byteSize();
            MemorySegment oldp = arena.allocate(KINFO_PROC);
            MemorySegment oldlenp = arena.allocate(JAVA_LONG);
            oldlenp.set(JAVA_LONG, 0, oldpSize);

            P_FLAG.set(oldp, 0L, 0);
            int result = (int) SYSCTL.invokeExact(nameSegment, 4, oldp, oldlenp, NULL, 0L);
            if (result != 0) {
                throw new NativeResultException("Sysctl debug checking status is unsuccess", result);
            }

            int pflag = (int) P_FLAG.get(oldp, 0L);
            return (pflag & 0x00000800) != 0;
        } catch (NativeResultException e) {
            throw e;
        } catch (Throwable e) {
            throw new NativeSystemException("Unable check application debugger", e);
        }
    }
}