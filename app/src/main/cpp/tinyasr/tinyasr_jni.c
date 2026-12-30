/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 *
 * JNI bridge for Telegram TinyASR (Apache-2.0). The C API is not thread-safe
 * per object; Kotlin calls stay on the voice recognition thread.
 */
#include <android/log.h>
#include <jni.h>
#include <stdlib.h>
#include <string.h>

#include "tinyasr.h"

#define LOG_TAG "TinyASR"

static tinyasr_models *g_models = NULL;
static tinyasr_session *g_session = NULL;

static void clear_session(void) {
    if (g_session != NULL) {
        tinyasr_session_free(g_session);
        g_session = NULL;
    }
}

static void clear_models(void) {
    clear_session();
    if (g_models != NULL) {
        tinyasr_free(g_models);
        g_models = NULL;
    }
}

JNIEXPORT jboolean JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeLoad(
    JNIEnv *env, jobject thiz, jstring asr_path, jstring vad_path) {
    (void)thiz;
    clear_models();
    const char *asr = (*env)->GetStringUTFChars(env, asr_path, NULL);
    const char *vad = (*env)->GetStringUTFChars(env, vad_path, NULL);
    char err[512];
    err[0] = '\0';
    g_models = tinyasr_load_file(asr, vad, err, sizeof err);
    (*env)->ReleaseStringUTFChars(env, asr_path, asr);
    (*env)->ReleaseStringUTFChars(env, vad_path, vad);
    if (g_models == NULL) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "load failed: %s", err);
        return JNI_FALSE;
    }
    tinyasr_set_threads(g_models, 2);
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeBegin(
    JNIEnv *env, jobject thiz, jstring lang) {
    (void)thiz;
    clear_session();
    if (g_models == NULL) return JNI_FALSE;
    const char *code = (*env)->GetStringUTFChars(env, lang, NULL);
    char err[512];
    err[0] = '\0';
    g_session = tinyasr_session_new(g_models, code, NULL, 4, 0, err, sizeof err);
    (*env)->ReleaseStringUTFChars(env, lang, code);
    if (g_session == NULL) {
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "session failed: %s", err);
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

JNIEXPORT jstring JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativePush(
    JNIEnv *env, jobject thiz, jfloatArray pcm) {
    (void)thiz;
    if (g_session == NULL || pcm == NULL) return (*env)->NewStringUTF(env, "[]");
    jsize n = (*env)->GetArrayLength(env, pcm);
    if (n <= 0) return (*env)->NewStringUTF(env, "[]");
    jfloat *samples = (*env)->GetFloatArrayElements(env, pcm, NULL);
    const char *json = tinyasr_session_push(g_session, samples, (size_t)n);
    (*env)->ReleaseFloatArrayElements(env, pcm, samples, JNI_ABORT);
    return (*env)->NewStringUTF(env, json != NULL ? json : "[]");
}

JNIEXPORT jstring JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeFinish(
    JNIEnv *env, jobject thiz) {
    (void)thiz;
    if (g_session == NULL) return (*env)->NewStringUTF(env, "[]");
    const char *json = tinyasr_session_finish(g_session);
    jstring out = (*env)->NewStringUTF(env, json != NULL ? json : "[]");
    clear_session();
    return out;
}

JNIEXPORT void JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeRelease(
    JNIEnv *env, jobject thiz) {
    (void)env;
    (void)thiz;
    clear_models();
}
