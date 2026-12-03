#include "platform_android_storage.h"

#include "game/sys/port_log.h"

#include <SDL3/SDL.h>
#include <jni.h>

enum { PICK_GAME_FOLDER_MESSAGE = 0x8001 };

static SDL_AtomicInt picker_done;
static SDL_AtomicInt picker_succeeded;
static char picker_error[256];

JNIEXPORT void JNICALL Java_com_bytesnrust_spiriteddrive_ShieldActivity_nativeGameFolderResult(
    JNIEnv *env, jclass type, jboolean succeeded, jstring error)
{
    (void)type;
    picker_error[0] = '\0';
    if (error != NULL) {
        const char *text = (*env)->GetStringUTFChars(env, error, NULL);
        if (text != NULL) {
            SDL_strlcpy(picker_error, text, sizeof picker_error);
            (*env)->ReleaseStringUTFChars(env, error, text);
        }
    }
    SDL_SetAtomicInt(&picker_succeeded, succeeded == JNI_TRUE);
    SDL_SetAtomicInt(&picker_done, 1);
}

bool platform_android_pick_game_folder(char *out, size_t out_size)
{
    if (out == NULL || out_size == 0) return false;
    out[0] = '\0';
    const char *const internal = SDL_GetAndroidInternalStoragePath();
    if (internal == NULL) {
        port_log("Android storage: could not get app-private storage: %s\n", SDL_GetError());
        return false;
    }

    SDL_SetAtomicInt(&picker_done, 0);
    SDL_SetAtomicInt(&picker_succeeded, 0);
    picker_error[0] = '\0';
    if (!SDL_SendAndroidMessage(PICK_GAME_FOLDER_MESSAGE, 0)) {
        port_log("Android storage: could not open the game-data picker: %s\n", SDL_GetError());
        return false;
    }
    while (!SDL_GetAtomicInt(&picker_done)) {
        SDL_Event event;
        while (SDL_PollEvent(&event)) {
            if (event.type == SDL_EVENT_QUIT) return false;
        }
        SDL_Delay(20);
    }
    if (!SDL_GetAtomicInt(&picker_succeeded)) {
        if (picker_error[0] != '\0') port_log("Android storage: game-data import failed: %s\n", picker_error);
        return false;
    }

    const int n = SDL_snprintf(out, out_size, "%s/gamedata-import", internal);
    if (n < 0 || (size_t)n >= out_size) {
        out[0] = '\0';
        port_log("Android storage: app-private game-data path does not fit\n");
        return false;
    }
    return true;
}
