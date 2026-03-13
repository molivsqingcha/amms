package com.amms.module.system.controller;

import com.amms.common.result.R;
import com.amms.module.system.entity.SysMessage;
import com.amms.module.system.service.SysMessageService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class SysMessageController {

    private final SysMessageService sysMessageService;

    @GetMapping
    public R<IPage<SysMessage>> getMyMessages(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<SysMessage> result = sysMessageService.getMyMessages(page, size);
        return R.ok(result);
    }

    @PutMapping("/{id}/read")
    public R<Void> markRead(@PathVariable Long id) {
        sysMessageService.markRead(id);
        return R.ok();
    }

    @GetMapping("/unread-count")
    public R<Long> getUnreadCount() {
        Long count = sysMessageService.getUnreadCount();
        return R.ok(count);
    }
}
