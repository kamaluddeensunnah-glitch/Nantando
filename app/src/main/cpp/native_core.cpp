#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_nantando_switchoffline_emulator_NativeCoreBridge_nativeCoreStatus(
    JNIEnv* environment,
    jobject) {
    return environment->NewStringUTF(
        "unavailable:no compatible emulator core is linked into this build");
}
