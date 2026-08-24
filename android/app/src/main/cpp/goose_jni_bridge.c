#include <jni.h>
#include <string.h>

// Rust C-FFI functions from goose_core
extern char *goose_bridge_handle_json(const char *request_json);
extern char *goose_core_version_json(void);
extern void goose_bridge_free_string(char *value);

JNIEXPORT jstring JNICALL
Java_com_goose_bridge_GooseRustBridge_nativeBridgeHandleJson(
    JNIEnv *env, jobject thiz, jstring request_json) {
    const char *c_request = (*env)->GetStringUTFChars(env, request_json, NULL);
    if (c_request == NULL) return NULL;

    char *c_response = goose_bridge_handle_json(c_request);
    (*env)->ReleaseStringUTFChars(env, request_json, c_request);

    if (c_response == NULL) return NULL;

    jstring result = (*env)->NewStringUTF(env, c_response);
    goose_bridge_free_string(c_response);
    return result;
}

JNIEXPORT jstring JNICALL
Java_com_goose_bridge_GooseRustBridge_nativeCoreVersionJson(
    JNIEnv *env, jobject thiz) {
    char *c_version = goose_core_version_json();
    if (c_version == NULL) return NULL;

    jstring result = (*env)->NewStringUTF(env, c_version);
    goose_bridge_free_string(c_version);
    return result;
}
