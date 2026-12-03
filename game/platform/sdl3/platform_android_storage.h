#ifndef TNFS_PLATFORM_ANDROID_STORAGE_H
#define TNFS_PLATFORM_ANDROID_STORAGE_H

#include <stdbool.h>
#include <stddef.h>

bool platform_android_pick_game_folder(char *out, size_t out_size);
bool platform_android_pick_game_iso(char *out, size_t out_size);
void platform_android_cleanup_game_folder(void);

#endif
