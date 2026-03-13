package com.amms.module.parts.controller;

import com.amms.common.result.R;
import com.amms.module.parts.entity.Parts;
import com.amms.module.parts.service.PartsService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartsController {

    private final PartsService partsService;

    @GetMapping
    public R<IPage<Parts>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String partsName) {
        IPage<Parts> result = partsService.getPage(page, size, partsName);
        return R.ok(result);
    }

    @PostMapping
    public R<Void> create(@RequestBody Parts parts) {
        partsService.create(parts);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Parts parts) {
        parts.setId(id);
        partsService.update(parts);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        partsService.delete(id);
        return R.ok();
    }

    @PostMapping("/{id}/stock-in")
    public R<Void> stockIn(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        partsService.stockIn(id, params);
        return R.ok();
    }

    @PostMapping("/{id}/stock-out")
    public R<Void> stockOut(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        partsService.stockOut(id, params);
        return R.ok();
    }
}
