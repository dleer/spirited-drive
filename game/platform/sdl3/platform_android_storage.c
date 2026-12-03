#include "platform_android_storage.h"

#include "game/sys/port_log.h"

#include <SDL3/SDL.h>
#include <SDL3/SDL_system.h>
#include <jni.h>

enum { FIND_GAME_DATA_MESSAGE = 0x8001 };

static SDL_AtomicInt finder_done;
static SDL_AtomicInt finder_succeeded;
static char game_data_paths[8192];
static char finder_error[256];

JNIEXPORT void JNICALL Java_com_bytesnrust_spiriteddrive_ShieldActivity_nativeGameDataCandidatesResult(JNIEnv *env, jclass type,
                                                                                                     jboolean succeeded, jstring paths, jstring error)
{
    (void)type;
    jboolean result = succeeded;
    bool paths_too_long = false;
    game_data_paths[0] = '\0';
    finder_error[0] = '\0';
    if (paths != NULL) {
        const char *text = (*env)->GetStringUTFChars(env, paths, NULL);
        if (text != NULL) {
            paths_too_long = SDL_strlcpy(game_data_paths, text, sizeof game_data_paths) >= sizeof game_data_paths;
            (*env)->ReleaseStringUTFChars(env, paths, text);
        }
    }
    if (error != NULL) {
        const char *text = (*env)->GetStringUTFChars(env, error, NULL);
        if (text != NULL) {
            SDL_strlcpy(finder_error, text, sizeof finder_error);
            (*env)->ReleaseStringUTFChars(env, error, text);
        }
    }
    if (paths_too_long) {
        game_data_paths[0] = '\0';
        SDL_strlcpy(finder_error, "The discovered game-data paths are too long", sizeof finder_error);
        result = JNI_FALSE;
    } else if (result == JNI_TRUE && game_data_paths[0] == '\0') {
        SDL_strlcpy(finder_error, "No readable game-data paths were returned", sizeof finder_error);
        result = JNI_FALSE;
    }
    SDL_SetAtomicInt(&finder_succeeded, result == JNI_TRUE);
    SDL_SetAtomicInt(&finder_done, 1);
}

bool platform_android_find_game_data_candidates(char *out, size_t out_size, char *error, size_t error_size)
{
    if (out == NULL || out_size == 0) return false;
    out[0] = '\0';
    if (error != NULL && error_size > 0) error[0] = '\0';
    SDL_SetAtomicInt(&finder_done, 0);
    SDL_SetAtomicInt(&finder_succeeded, 0);
    game_data_paths[0] = '\0';
    finder_error[0] = '\0';
    if (!SDL_SendAndroidMessage(FIND_GAME_DATA_MESSAGE, 0)) {
        port_log("Android storage: could not start shared-storage scan: %s\n", SDL_GetError());
        return false;
    }
    while (!SDL_GetAtomicInt(&finder_done)) {
        SDL_Event event;
        while (SDL_PollEvent(&event)) {
            if (event.type == SDL_EVENT_QUIT) return false;
        }
        SDL_Delay(20);
    }
    if (!SDL_GetAtomicInt(&finder_succeeded)) {
        if (error != NULL && error_size > 0) SDL_strlcpy(error, finder_error, error_size);
        if (finder_error[0] != '\0') port_log("Android storage: shared-storage scan failed: %s\n", finder_error);
        return false;
    }
    const int n = SDL_snprintf(out, out_size, "%s", game_data_paths);
    if (n < 0 || (size_t)n >= out_size) {
        out[0] = '\0';
        port_log("Android storage: discovered game-data path does not fit\n");
        return false;
    }
    return true;
}
