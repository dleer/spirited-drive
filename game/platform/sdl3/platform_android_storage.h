#ifndef TNFS_PLATFORM_ANDROID_STORAGE_H
#define TNFS_PLATFORM_ANDROID_STORAGE_H

#include <stdbool.h>
#include <stddef.h>

/* Returns newline-separated candidate roots; native validation selects a complete installation. */
bool platform_android_find_game_data_candidates(char *out, size_t out_size, char *error, size_t error_size);

#endif
