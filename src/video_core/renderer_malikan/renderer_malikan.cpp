// SPDX-FileCopyrightText: Copyright 2026 Sakura Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

#include "video_core/renderer_malikan/renderer_malikan.h"

#include <atomic>
#include <utility>

#include "common/logging.h"

namespace VideoCore {

namespace {

constexpr uint32_t kVendorArmMali = 0x13B5U;
std::atomic<bool> g_perf_defaults_pending{true};

} // namespace

RendererMalikan::RendererMalikan(MalikanDeviceInfo info) : device_info_(std::move(info)) {
    if (!device_info_.is_mali) {
        if (device_info_.is_panvk) {
            device_info_.mali_afrc = false;
            device_info_.mali_fast_math = false;
            LOG_INFO(Render_Vulkan,
                     "[Malikan] PanVK detected on {}; proprietary Mali shortcuts disabled.",
                     device_info_.device_name);
            return;
        }
        LOG_INFO(Render_Vulkan, "[Malikan] Renderer created on {} (standard Vulkan profile).",
                 device_info_.device_name);
        return;
    }

    // Proprietary ARM Mali driver path: disable conditional rendering workaround and track options.
    device_info_.disable_conditional_rendering = true;
    const bool known_mali = (device_info_.vendor_id == kVendorArmMali) || device_info_.is_mali;
    if (!known_mali && device_info_.mali_afrc) {
        device_info_.mali_afrc = device_info_.astc_decode_mode;
    }
    if (!device_info_.cpu_assist_enabled) {
        device_info_.cpu_assist_workers = 0;
    }

    LOG_INFO(Render_Vulkan,
             "[Malikan] Proprietary Mali profile active on {} (AFRC={}, FastMath={})",
             device_info_.device_name, device_info_.mali_afrc, device_info_.mali_fast_math);
}

bool RendererMalikan::ApplyPerformanceProfile(MalikanPerformanceDefaults& out_defaults) {
    bool expected = true;
    if (!g_perf_defaults_pending.compare_exchange_strong(expected, false)) {
        return false;
    }

    out_defaults.max_anisotropy_or_mode = 5;
    out_defaults.native_1x_resolution = true;
    out_defaults.bilinear_filter = true;
    out_defaults.mailbox_present = true;
    out_defaults.async_gpu = true;
    out_defaults.eds3_quirk_gated = true;
    out_defaults.dynamic_vertex_input = true;
    out_defaults.reactive_flushing = true;
    out_defaults.low_gpu_accuracy = true;
    if (out_defaults.min_stream_buffer_mib < 100) {
        out_defaults.min_stream_buffer_mib = 100;
    }
    if (out_defaults.max_workers_cap >= 4) {
        out_defaults.max_workers_cap = 3;
    }

    LOG_INFO(Render_Vulkan,
             "[Malikan] Performance defaults applied once: native 1x + bilinear, mailbox present, "
             "async GPU, EDS3 (quirk-gated) + dynamic vertex input, reactive flushing, low GPU "
             "accuracy (stream_buf>={} MiB, workers<={})",
             out_defaults.min_stream_buffer_mib, out_defaults.max_workers_cap);
    return true;
}

} // namespace VideoCore
