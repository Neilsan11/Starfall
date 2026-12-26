// SPDX-FileCopyrightText: Copyright 2026 Sakura Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

#pragma once

#include <cstdint>

#include "common/logging.h"

namespace Vulkan {

/// Per-render-pass telemetry counters logged every 600 frames when
/// `Settings::values.renderer_tileflow_counters` is enabled.
struct TileFlowStats {
    uint64_t frames = 0;
    uint64_t pass_begins = 0;
    uint64_t pass_breaks = 0;
    uint64_t breaks_other = 0;
    uint64_t breaks_upload = 0;
    uint64_t breaks_download = 0;
    uint64_t breaks_layout = 0;
    uint64_t breaks_compute = 0;
    uint64_t breaks_blit = 0;
    uint64_t breaks_bufcopy = 0;
    uint64_t breaks_present = 0;
    uint64_t clear_loadop_hits = 0;
    uint64_t clear_loadop_misses = 0;
    uint64_t store_elide_passes = 0;
    uint64_t store_elide_atts = 0;
    uint64_t draw_burst_groups = 0;
    uint64_t draw_burst_draws = 0;
    uint64_t tick_counter = 0;

    void MaybeLogTick(bool counters_enabled) {
        ++tick_counter;
        if (tick_counter < 600) {
            return;
        }
        tick_counter = 0;
        if (!counters_enabled) {
            return;
        }
        LOG_INFO(Render_Vulkan,
                 "[TileFlow] totals: frames={} pass_begins={} pass_breaks={} "
                 "breaks[other={} upload={} download={} layout={} compute={} "
                 "blit={} bufcopy={} present={}] clear_loadop[{} hits / {} misses] "
                 "store_elide[{} passes / {} atts] draw_burst[{} groups / {} draws]",
                 frames, pass_begins, pass_breaks, breaks_other, breaks_upload, breaks_download,
                 breaks_layout, breaks_compute, breaks_blit, breaks_bufcopy, breaks_present,
                 clear_loadop_hits, clear_loadop_misses, store_elide_passes, store_elide_atts,
                 draw_burst_groups, draw_burst_draws);
    }
};

} // namespace Vulkan
