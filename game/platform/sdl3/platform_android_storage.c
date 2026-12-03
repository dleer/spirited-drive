#include "platform_android_storage.h"

#include "game/sys/port_log.h"

#include <SDL3/SDL.h>
#include <SDL3/SDL_system.h>
#include <jni.h>

enum { PICK_GAME_FOLDER_MESSAGE = 0x8001, CLEAN_GAME_FOLDER_MESSAGE = 0x8002, PICK_GAME_ISO_MESSAGE = 0x8003 };

static SDL_AtomicInt picker_done;
static SDL_AtomicInt cleanup_done;
static SDL_AtomicInt cleanup_succeeded;
static SDL_AtomicInt picker_succeeded;
static char picker_error[256];

static SDL_EnumerationResult SDLCALL remove_child(void *userdata, const char *directory, const char *name)
{
    bool *const succeeded = userdata;
    char path[2048];
    const int n = SDL_snprintf(path, sizeof path, "%s/%s", directory, name);
    if (n < 0 || (size_t)n >= sizeof path) {
        *succeeded = false;
        return SDL_ENUM_FAILURE;
    }

    SDL_PathInfo info;
    if (SDL_GetPathInfo(path, &info) && info.type == SDL_PATHTYPE_DIRECTORY &&
        !SDL_EnumerateDirectory(path, remove_child, userdata)) {
        *succeeded = false;
        return SDL_ENUM_FAILURE;
    }
    if (!SDL_RemovePath(path)) {
        *succeeded = false;
        return SDL_ENUM_FAILURE;
    }
    return SDL_ENUM_CONTINUE;
}

static void remove_import(void)
{
    const char *const internal = SDL_GetAndroidInternalStoragePath();
    char path[2048];
    if (internal == NULL) {
        port_log("Android storage: could not get app-private storage for cleanup: %s\n", SDL_GetError());
        return;
    }
    const int n = SDL_snprintf(path, sizeof path, "%s/gamedata-import", internal);
    if (n < 0 || (size_t)n >= sizeof path) {
        port_log("Android storage: import cleanup path does not fit\n");
        return;
    }
    bool succeeded = true;
    SDL_PathInfo info;
    if (!SDL_GetPathInfo(path, &info)) return;
    if (info.type == SDL_PATHTYPE_DIRECTORY) succeeded = SDL_EnumerateDirectory(path, remove_child, &succeeded);
    if (!succeeded || !SDL_RemovePath(path)) port_log("Android storage: could not clean imported game data: %s\n", SDL_GetError());
}

JNIEXPORT void JNICALL Java_com_bytesnrust_spiriteddrive_ShieldActivity_nativeGameFolderResult(JNIEnv *env, jclass type, jboolean succeeded,
                                                                                              jstring error)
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

JNIEXPORT void JNICALL Java_com_bytesnrust_spiriteddrive_ShieldActivity_nativeGameFolderCleanupResult(JNIEnv *env, jclass type, jboolean succeeded)
{
    (void)env;
    (void)type;
    SDL_SetAtomicInt(&cleanup_succeeded, succeeded == JNI_TRUE);
    SDL_SetAtomicInt(&cleanup_done, 1);
}

static bool pick_game_data(char *out, size_t out_size, int message, const char *selected_file)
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
    if (!SDL_SendAndroidMessage(message, 0)) {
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

    const int n = selected_file != NULL
        ? SDL_snprintf(out, out_size, "%s/gamedata-import/%s", internal, selected_file)
        : SDL_snprintf(out, out_size, "%s/gamedata-import", internal);
    if (n < 0 || (size_t)n >= out_size) {
        out[0] = '\0';
        port_log("Android storage: app-private game-data path does not fit\n");
        return false;
    }
    return true;
}

bool platform_android_pick_game_folder(char *out, size_t out_size)
{
    return pick_game_data(out, out_size, PICK_GAME_FOLDER_MESSAGE, NULL);
}

bool platform_android_pick_game_iso(char *out, size_t out_size)
{
    return pick_game_data(out, out_size, PICK_GAME_ISO_MESSAGE, "selected.iso");
}

void platform_android_cleanup_game_folder(void)
{
    SDL_SetAtomicInt(&cleanup_done, 0);
    SDL_SetAtomicInt(&cleanup_succeeded, 0);
    if (!SDL_SendAndroidMessage(CLEAN_GAME_FOLDER_MESSAGE, 0)) {
        remove_import();
        return;
    }
    while (!SDL_GetAtomicInt(&cleanup_done)) SDL_Delay(10);
    if (!SDL_GetAtomicInt(&cleanup_succeeded)) remove_import();
}
