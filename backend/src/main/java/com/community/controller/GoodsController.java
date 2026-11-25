package com.community.controller;

import com.community.common.Result;
import com.community.entity.Goods;
import com.community.mapper.GoodsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 商品管理控制器
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsMapper goodsMapper;

    /** 分页查询商品列表 */
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String goodsName,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) Long supplierId,
                          @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.findList(goodsName, categoryId, supplierId, status);
        return Result.success(new PageInfo<>(list));
    }

    /** 查询商品详情 */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(goodsMapper.findById(id));
    }

    /** 新增商品 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Goods goods) {
        goods.setStatus(0); // 默认待审核
        goods.setSales(0);
        goodsMapper.insert(goods);
        return Result.success("商品发布成功，等待审核");
    }

    /** 更新商品 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Goods goods) {
        goodsMapper.update(goods);
        return Result.success("更新成功");
    }

    /** 商品审核 */
    @PutMapping("/audit/{id}")
    public Result<?> audit(@PathVariable Long id, @RequestParam Integer status,
                           @RequestParam(required = false) String reason) {
        Goods goods = new Goods();
        goods.setId(id);
        goods.setStatus(status);
        if (reason != null && !reason.isEmpty()) {
            goods.setAuditReason(reason);
        }
        goodsMapper.update(goods);
        return Result.success(status == 1 ? "审核通过" : "审核拒绝");
    }

    /** 商品上下架 */
    @PutMapping("/toggleStatus/{id}")
    public Result<?> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        Goods goods = new Goods();
        goods.setId(id);
        goods.setStatus(status);
        goodsMapper.update(goods);
        return Result.success(status == 1 ? "已上架" : "已下架");
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        goodsMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
