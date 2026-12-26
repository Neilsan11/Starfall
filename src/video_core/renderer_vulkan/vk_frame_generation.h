// SPDX-FileCopyrightText: Copyright 2026 Starfall / Sakura Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

#pragma once

#include "common/common_types.h"
#include "video_core/vulkan_common/vulkan_memory_allocator.h"
#include "video_core/vulkan_common/vulkan_wrapper.h"

namespace Vulkan {

class Device;

struct FrameGenPushConstants {
    f32 alpha;
    f32 flow_scale;
    u32 perf_mode;
    u32 width;
    u32 height;
};

/// Manages Vulkan compute pipeline and history/output images for temporal frame interpolation.
class FrameInterpolator {
public:
    explicit FrameInterpolator(const Device& device, MemoryAllocator& memory_allocator);
    ~FrameInterpolator();

    /// Ensures pipeline and images exist for the requested resolution. Returns false if unsupported.
    bool Prepare(u32 width, u32 height, VkFormat view_format);

    bool HasPreviousFrame() const {
        return has_prev_frame;
    }

    void ResetHistory() {
        has_prev_frame = false;
    }

    /// Records compute dispatch interpolating between `prev_image` and `curr_view`.
    /// Assumes `curr_view`'s underlying image is in SHADER_READ_ONLY_OPTIMAL layout.
    /// Leaves `interp_image` in TRANSFER_SRC_OPTIMAL layout.
    void RecordInterpolate(vk::CommandBuffer cmdbuf, VkImageView curr_view, f32 alpha,
                           f32 flow_scale, bool perf_mode);

    /// Copies `curr_image` (already in TRANSFER_SRC_OPTIMAL) into `prev_image` and transitions
    /// `prev_image` into SHADER_READ_ONLY_OPTIMAL for the next frame.
    void RecordCapturePrevious(vk::CommandBuffer cmdbuf, VkImage curr_image, u32 src_width,
                               u32 src_height);

    VkImage OutputImage() const {
        return *interp_image;
    }

private:
    bool InitPipeline();
    bool CreateImages(u32 width, u32 height);

    const Device& device;
    MemoryAllocator& memory_allocator;

    vk::Sampler linear_sampler;
    vk::DescriptorSetLayout descriptor_set_layout;
    vk::DescriptorPool descriptor_pool;
    vk::DescriptorSets descriptor_sets;
    vk::PipelineLayout pipeline_layout;
    vk::Pipeline pipeline;

    vk::Image prev_image;
    vk::ImageView prev_view;
    vk::Image interp_image;
    vk::ImageView interp_view;

    u32 current_width = 0;
    u32 current_height = 0;
    VkFormat image_format = VK_FORMAT_R8G8B8A8_UNORM;
    bool pipeline_initialized = false;
    bool pipeline_failed = false;
    bool has_prev_frame = false;
};

} // namespace Vulkan
