#define __STDC_WANT_LIB_EXT1__ 1

#include <jni.h>
#include <dlfcn.h>
#include <mach-o/dyld.h>
#include <sys/types.h>
#include <sys/ptrace.h>
#include <unistd.h>
#include <sys/sysctl.h>
#include <sys/resource.h>
#include <sys/syscall.h>
#include <chrono>
#include <cstring>
#include "../splash.h"
#include "../launcher.h"
#include "../auth.h"

#include <iostream>
#include <filesystem>
#include <string>
#include <vector>
#include <thread>
#include <cstdlib>

namespace fs = std::filesystem;

static jmethodID getSplashStatusValue;
static jmethodID getSplashStatusMsgSize;
static jmethodID getSplashStatusMsg;
static bool JNIInited = false;

static void initJNI(JNIEnv* env) {
    if (!JNIInited) {
        jclass splashStatus = env->FindClass("com/plovdev/pornviewer/system/launcher/LauncherApi$SplashStatus");
        getSplashStatusValue = env->GetMethodID(splashStatus, "value", "()I");
        getSplashStatusMsgSize = env->GetMethodID(splashStatus, "messageLength", "()I");
        getSplashStatusMsg = env->GetMethodID(splashStatus, "message", "()Ljava/lang/String;");
        JNIInited = true;
    }
}

static void throwJNIException(JNIEnv* env, const char* clsName, const char* msg) {
    if (env != nullptr && clsName != nullptr) {
        jclass error = env->FindClass(clsName);
        if (error != nullptr) {
            env->ThrowNew(error, msg);
            env->DeleteLocalRef(error);
        }
    }
}

extern "C" {
    JNIEXPORT void JNICALL Java_com_plovdev_pornviewer_system_launcher_LauncherApi_updateSplash(JNIEnv* env, jclass cls, jobject status) {
        initJNI(env);
        SplashUpdate update;
        update.value = env->CallIntMethod(status, getSplashStatusValue);
        update.msgSize = env->CallIntMethod(status, getSplashStatusMsgSize);

        jstring jmsg = (jstring) env->CallObjectMethod(status, getSplashStatusMsg);
        if (jmsg == nullptr) {
            update.message = nullptr;
            return;
        }
        const char* message = env->GetStringUTFChars(jmsg, nullptr);
        update.message = message;
        updateSplash(&update);
        env->ReleaseStringUTFChars(jmsg, message);
    }

    JNIEXPORT void JNICALL Java_com_plovdev_pornviewer_system_launcher_LauncherApi_closeSplash(JNIEnv* env, jclass cls) {
        closeSplash();
    }

    JNIEXPORT jbyteArray JNICALL Java_com_plovdev_pornviewer_system_launcher_LauncherApi_requestAppPin(JNIEnv* env, jclass) {
        initJNI(env);
        uint8_t* outputText = nullptr;
        int32_t outputTextSize = 0;

        int32_t code = requestInput(&outputText, &outputTextSize);
        if (code == 0 && outputText != nullptr) {
            if (outputTextSize <= 0) {
                std::free(outputText);
                return env->NewByteArray(0); // allow empty input
            }
            jbyteArray receivedPassword = env->NewByteArray(outputTextSize);
            if (receivedPassword == nullptr) {
                memset_s(outputText, (size_t)outputTextSize + 2, 0, (size_t)outputTextSize + 2);
                std::free(outputText);
                return nullptr;
            }
            env->SetByteArrayRegion(receivedPassword, 0, outputTextSize, reinterpret_cast<const jbyte*>(outputText));
            memset_s(outputText, (size_t)outputTextSize + 2, 0, (size_t)outputTextSize + 2);
            std::free(outputText);
            return receivedPassword;
        } else {
            switch (code) {
                case -3:
                    throwJNIException(env, "com/plovdev/pornviewer/system/exceptions/NativeSystemException", "Unknown native exception in requestAppPin method");
                    break;
                case -2:
                    throwJNIException(env, "org/plovdev/keyer/exceptions/AuthenticationCanceledException", "User has canceled operation");
                    break;
                case -1:
                    throwJNIException(env, "java/lang/IllegalArgumentException", "Illegal arguments in native function");
                    break;
            }
            return nullptr;
        }
    }
}

static bool isDebuggerAttached() {
    int mib[4] = { CTL_KERN, KERN_PROC, KERN_PROC_PID, getpid() };
    struct kinfo_proc info{};
    size_t size = sizeof(info);

    if (sysctl(mib, 4, &info, &size, nullptr, 0) != 0) {
        return true;
    }
    return (info.kp_proc.p_flag & P_TRACED) != 0;
}

static bool hasSuspiciousDylibs() {
    uint32_t count = _dyld_image_count();
    for (uint32_t i = 0; i < count; ++i) {
        const char* name = _dyld_get_image_name(i);
        if (!name) continue;
        if (std::strstr(name, "frida") != nullptr ||
            std::strstr(name, "Frida") != nullptr ||
            std::strstr(name, "Substrate") != nullptr ||
            std::strstr(name, "cycript") != nullptr) {
            return true;
        }
    }
    return false;
}

static void initNativeProtection() {
    #pragma clang diagnostic push
    #pragma clang diagnostic ignored "-Wdeprecated-declarations"
    syscall(SYS_ptrace, PT_DENY_ATTACH, 0, nullptr, 0);
    #pragma clang diagnostic pop

    struct rlimit rl{0, 0};
    setrlimit(RLIMIT_CORE, &rl);

    if (isDebuggerAttached() || hasSuspiciousDylibs()) {
        _exit(45);
    }

    std::thread watchdog([]() {
        while (true) {
            std::this_thread::sleep_for(std::chrono::seconds(15));
            if (isDebuggerAttached() || hasSuspiciousDylibs()) {
                _exit(45);
            }
        }
    });
    watchdog.detach();
}

int main(int argc, char* argv[]) {
    initNativeProtection();
    initSplashScreen();

    unsetenv("JAVA_TOOL_OPTIONS");
    unsetenv("_JAVA_OPTIONS");
    unsetenv("JDK_JAVA_OPTIONS");
    unsetenv("CLASSPATH");
    unsetenv("DYLD_INSERT_LIBRARIES");

    uint32_t bufSize = 0;
    _NSGetExecutablePath(nullptr, &bufSize);
    std::string rawExePath(bufSize, '\0');
    if (_NSGetExecutablePath(rawExePath.data(), &bufSize) != 0) {
        std::cerr << "Error receive executable file path\n";
        return 1;
    }

    fs::path exeDir = fs::canonical(rawExePath).parent_path();

    // =========================================================================
    fs::path runtimeDir = exeDir / "pornviewer-runtime";
    fs::path modsDir    = exeDir / "mods";
    std::string mainModuleName = "app";
    std::string mainClassName  = "com/plovdev/pornviewer/PornViewer";
    // =========================================================================

    fs::path jvmLibPath = runtimeDir / "lib/server/libjvm.dylib";
    if (!fs::exists(jvmLibPath)) {
        jvmLibPath = runtimeDir / "Contents/Home/lib/server/libjvm.dylib";
    }

    if (!fs::exists(jvmLibPath)) {
        std::cerr << "JVM lib not found: " << jvmLibPath << "\n";
        return 1;
    }

    fs::path jliLibPath = runtimeDir / "lib/libjli.dylib";
    if (!fs::exists(jliLibPath)) {
        jliLibPath = runtimeDir / "lib/jli/libjli.dylib";
    }
    if (fs::exists(jliLibPath)) {
        dlopen(jliLibPath.c_str(), RTLD_NOW | RTLD_GLOBAL);
    }

    void* jvmHandle = dlopen(jvmLibPath.c_str(), RTLD_NOW | RTLD_LOCAL);
    if (!jvmHandle) {
        std::cerr << "dlopen error: " << dlerror() << "\n";
        return 1;
    }

    using CreateJavaVM_t = jint (JNICALL *)(JavaVM**, void**, void*);
    auto createJavaVM = reinterpret_cast<CreateJavaVM_t>(dlsym(jvmHandle, "JNI_CreateJavaVM"));
    if (!createJavaVM) {
        std::cerr << "Entry point JNI_CreateJavaVM not found\n";
        dlclose(jvmHandle);
        return 1;
    }

    std::vector<std::string> optionStrings = {
        "--enable-native-access=plovdev.keyer,systemapi,io.github.willena.sqlitejdbc,javafx.graphics",
        "--sun-misc-unsafe-memory-access=allow",
        "-Djdk.instrument.traceUsage",
        "-Dcom.sun.management.jmxremote=false",
        "-XX:-CreateCoredumpOnCrash",
        "-XX:-HeapDumpOnOutOfMemoryError",
        "-XX:ErrorFile=/dev/null",
        "-XX:+DisableAttachMechanism",
        "-Dsun.java2d.metal=false",
        "-Xverify:all",
        "--add-modules=" + mainModuleName,
        "-Djdk.module.main=" + mainModuleName
    };

    if (fs::exists(modsDir)) {
        optionStrings.push_back("--module-path=" + modsDir.string());
    }

    std::vector<JavaVMOption> vmOptions(optionStrings.size());
    for (size_t i = 0; i < optionStrings.size(); ++i) {
        vmOptions[i].optionString = const_cast<char*>(optionStrings[i].c_str());
        vmOptions[i].extraInfo = nullptr;
    }

    JavaVMInitArgs vmArgs{};
    vmArgs.version = JNI_VERSION_21;
    vmArgs.nOptions = static_cast<jint>(vmOptions.size());
    vmArgs.options = vmOptions.data();
    vmArgs.ignoreUnrecognized = JNI_FALSE;

    int exitCode = 0;

    std::thread jvmThread([&]() {
        JavaVM* jvm = nullptr;
        JNIEnv* env = nullptr;

        if (createJavaVM(&jvm, reinterpret_cast<void**>(&env), &vmArgs) != JNI_OK) {
            std::cerr << "Unable to create JVM exemplar\n";
            exitCode = 1;
            stopMainEventLoop();
            return;
        }

        jclass launcherApiClass = env->FindClass("com/plovdev/pornviewer/system/launcher/LauncherApi");
        if (!launcherApiClass || env->ExceptionCheck()) {
            env->ExceptionDescribe();
            std::cerr << "LauncherApi class not found\n";
            exitCode = 1;
            jvm->DestroyJavaVM();
            stopMainEventLoop();
            return;
        }

        JNINativeMethod methods[] = {
            {
                const_cast<char*>("updateSplash"),
                const_cast<char*>("(Lcom/plovdev/pornviewer/system/launcher/LauncherApi$SplashStatus;)V"),
                reinterpret_cast<void*>(&Java_com_plovdev_pornviewer_system_launcher_LauncherApi_updateSplash)
            },
            {
                const_cast<char*>("closeSplash"),
                const_cast<char*>("()V"),
                reinterpret_cast<void*>(&Java_com_plovdev_pornviewer_system_launcher_LauncherApi_closeSplash)
            },
            {
                const_cast<char*>("requestAppPin"),
                const_cast<char*>("()[B"),
                reinterpret_cast<void*>(&Java_com_plovdev_pornviewer_system_launcher_LauncherApi_requestAppPin)
            }
        };

        if (env->RegisterNatives(launcherApiClass, methods, 3) != JNI_OK || env->ExceptionCheck()) {
            env->ExceptionDescribe();
            std::cerr << "Failed to register native methods\n";
            exitCode = 1;
            jvm->DestroyJavaVM();
            stopMainEventLoop();
            return;
        }

        jclass mainClass = env->FindClass(mainClassName.c_str());
        if (!mainClass || env->ExceptionCheck()) {
            env->ExceptionDescribe();
            std::cerr << "Main class not found: " << mainClassName << "\n";
            exitCode = 1;
            jvm->DestroyJavaVM();
            stopMainEventLoop();
            return;
        }

        jmethodID mainMethod = env->GetStaticMethodID(mainClass, "main", "([Ljava/lang/String;)V");
        if (!mainMethod || env->ExceptionCheck()) {
            env->ExceptionDescribe();
            std::cerr << "main(String[]) not found\n";
            exitCode = 1;
            jvm->DestroyJavaVM();
            stopMainEventLoop();
            return;
        }

        jclass stringClass = env->FindClass("java/lang/String");
        jobjectArray javaArgs = env->NewObjectArray(argc - 1, stringClass, nullptr);
        for (int i = 1; i < argc; ++i) {
            jstring argStr = env->NewStringUTF(argv[i]);
            env->SetObjectArrayElement(javaArgs, i - 1, argStr);
            env->DeleteLocalRef(argStr);
        }

        env->CallStaticVoidMethod(mainClass, mainMethod, javaArgs);

        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            exitCode = 1;
        }

        jvm->DestroyJavaVM();
        stopMainEventLoop();
    });

    runMainEventLoop();
    if (jvmThread.joinable()) {
        jvmThread.join();
    }

    dlclose(jvmHandle);
    std::cout << "PornViewer finished with exit code: " << exitCode << std::endl;
    return exitCode;
}