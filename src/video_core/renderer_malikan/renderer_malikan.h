// SPDX-FileCopyrightText: Copyright 2026 Sakura Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

#pragma once

#include <cstdint>
#include <string>

namespace VideoCore {

/// Device profile inputs used by RendererMalikan for ARM Mali and Mesa PanVK GPUs.
struct MalikanDeviceInfo {
    std::string device_name;
    uint32_t driver_version = 0;
    uint32_t vendor_id = 0; // 0x13B5 == ARM Mali
    uint32_t driver_id = 0; // VkDriverId (e.g. VK_DRIVER_ID_ARM_PROPRIETARY / VK_DRIVER_ID_MESA_PANVK)
    bool is_mali = false;
    bool is_panvk = false;
    bool has_native_astc = false;
    bool astc_decode_mode = false;
    bool mali_afrc = false;
    bool mali_fast_math = false;
    bool cpu_assist_enabled = false;
    uint32_t cpu_assist_workers = 0;
    bool disable_conditional_rendering = false; // Workaround b027dc42ce
    bool disable_extended_dynamic_state_pre_r42 = false;
};

/// Performance defaults applied once when the Malikan Mali profile is active.
struct MalikanPerformanceDefaults {
    uint32_t max_anisotropy_or_mode = 5;
    bool native_1x_resolution = true;
    bool bilinear_filter = true;
    bool mailbox_present = true;
    bool async_gpu = true;
    bool eds3_quirk_gated = true;
    bool dynamic_vertex_input = true;
    bool reactive_flushing = true;
    bool low_gpu_accuracy = true;
    uint16_t min_stream_buffer_mib = 100;
    uint32_t max_workers_cap = 3;
};

class RendererMalikan {
public:
    explicit RendererMalikan(MalikanDeviceInfo info);
    ~RendererMalikan() = default;

    /// Applies the one-time Malikan performance defaults when enabled.
    static bool ApplyPerformanceProfile(MalikanPerformanceDefaults& out_defaults);

    const MalikanDeviceInfo& DeviceInfo() const {
        return device_info_;
    }

    bool UsingPanVK() const {
        return device_info_.is_panvk;
    }

    bool UsingTurboProfile() const {
        return device_info_.is_mali;
    }

private:
    MalikanDeviceInfo device_info_;
};

} // namespace VideoCore
