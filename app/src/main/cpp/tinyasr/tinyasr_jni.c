/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 *
 * JNI bridge for Telegram TinyASR (Apache-2.0). The C API is not thread-safe
 * per object; Kotlin calls stay on the voice recognition thread.
 */
#include <android/log.h>
#include <jni.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "tinyasr.h"
#include "tinylid.h"

#define LOG_TAG "TinyASR"

static tinyasr_models *g_models = NULL;
static tinyasr_session *g_session = NULL;
static TinylidModel *g_lid = NULL;

static uint8_t *read_file(const char *path, size_t *len_out) {
    FILE *f = fopen(path, "rb");
    if (f == NULL) return NULL;
    if (fseek(f, 0, SEEK_END) != 0) {
        fclose(f);
        return NULL;
    }
    long n = ftell(f);
    if (n <= 0 || fseek(f, 0, SEEK_SET) != 0) {
        fclose(f);
        return NULL;
    }
    uint8_t *buf = (uint8_t *)malloc((size_t)n);
    if (buf == NULL) {
        fclose(f);
        return NULL;
    }
    size_t got = fread(buf, 1, (size_t)n, f);
    fclose(f);
    if (got != (size_t)n) {
        free(buf);
        return NULL;
    }
    *len_out = (size_t)n;
    return buf;
}

static void clear_lid(void) {
    if (g_lid != NULL) {
        tinylid_free(g_lid);
        g_lid = NULL;
    }
}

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

JNIEXPORT jboolean JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeLidLoad(
    JNIEnv *env, jobject thiz, jstring lid_path, jstring vad_path) {
    (void)thiz;
    clear_lid();
    const char *lid = (*env)->GetStringUTFChars(env, lid_path, NULL);
    const char *vad = (*env)->GetStringUTFChars(env, vad_path, NULL);
    size_t lid_len = 0;
    size_t vad_len = 0;
    uint8_t *lid_bytes = read_file(lid, &lid_len);
    uint8_t *vad_bytes = read_file(vad, &vad_len);
    (*env)->ReleaseStringUTFChars(env, lid_path, lid);
    (*env)->ReleaseStringUTFChars(env, vad_path, vad);
    if (lid_bytes == NULL || vad_bytes == NULL) {
        free(lid_bytes);
        free(vad_bytes);
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "tinylid files missing");
        return JNI_FALSE;
    }
    g_lid = tinylid_load(lid_bytes, lid_len);
    free(lid_bytes);
    if (g_lid == NULL) {
        free(vad_bytes);
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "tinylid model rejected");
        return JNI_FALSE;
    }
    tinylid_set_threads(g_lid, 2);
    int vad_ok = tinylid_set_vad(g_lid, vad_bytes, vad_len);
    free(vad_bytes);
    if (vad_ok != 0) {
        clear_lid();
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "tinylid vad rejected");
        return JNI_FALSE;
    }
    return JNI_TRUE;
}

JNIEXPORT jint JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeLidSpeechMs(
    JNIEnv *env, jobject thiz, jfloatArray pcm) {
    (void)thiz;
    if (g_lid == NULL || pcm == NULL) return 0;
    jsize n = (*env)->GetArrayLength(env, pcm);
    if (n <= 0) return 0;
    jfloat *samples = (*env)->GetFloatArrayElements(env, pcm, NULL);
    float *speech = (float *)malloc((size_t)n * sizeof(float));
    if (speech == NULL) {
        (*env)->ReleaseFloatArrayElements(env, pcm, samples, JNI_ABORT);
        return 0;
    }
    int64_t heard = tinylid_speech(g_lid, samples, (size_t)n, speech);
    (*env)->ReleaseFloatArrayElements(env, pcm, samples, JNI_ABORT);
    free(speech);
    if (heard <= 0) return 0;
    return (jint)(heard * 1000 / 16000);
}

JNIEXPORT jstring JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeLidDetect(
    JNIEnv *env, jobject thiz, jfloatArray pcm, jstring candidates) {
    (void)thiz;
    if (g_lid == NULL || pcm == NULL || candidates == NULL) {
        return (*env)->NewStringUTF(env, "");
    }
    jsize n = (*env)->GetArrayLength(env, pcm);
    if (n <= 0) return (*env)->NewStringUTF(env, "");
    jfloat *samples = (*env)->GetFloatArrayElements(env, pcm, NULL);
    const char *langs = (*env)->GetStringUTFChars(env, candidates, NULL);
    char lang[32];
    float p = 0.f;
    lang[0] = '\0';
    int32_t rc = tinylid_detect(g_lid, samples, (size_t)n, langs, lang, sizeof lang, &p);
    (*env)->ReleaseFloatArrayElements(env, pcm, samples, JNI_ABORT);
    (*env)->ReleaseStringUTFChars(env, candidates, langs);
    if (rc != 1 || lang[0] == '\0') return (*env)->NewStringUTF(env, "");
    char out[48];
    snprintf(out, sizeof out, "%s\t%.4f", lang, p);
    return (*env)->NewStringUTF(env, out);
}

JNIEXPORT void JNICALL
Java_org_fcitx_fcitx5_android_data_voice_TinyAsrNative_nativeRelease(
    JNIEnv *env, jobject thiz) {
    (void)env;
    (void)thiz;
    clear_models();
    clear_lid();
}
