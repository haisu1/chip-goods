package com.campus.goodsmarket.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.entity.Goods;
import com.campus.goodsmarket.service.BrowseHistoryService;
import com.campus.goodsmarket.service.GoodsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "商品管理")
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    private final GoodsService goodsService;
    private final BrowseHistoryService browseHistoryService;

    public GoodsController(GoodsService goodsService, BrowseHistoryService browseHistoryService) {
        this.goodsService = goodsService;
        this.browseHistoryService = browseHistoryService;
    }

    @ApiOperation("商品列表")
    @GetMapping("/list")
    public Result<IPage<Goods>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Long categoryId) {
        IPage<Goods> page = goodsService.pageWithRelations(pageNum, pageSize, keyword, categoryId, 1);
        return Result.success(page);
    }

    @ApiOperation("商品详情")
    @GetMapping("/{id}")
    public Result<Goods> detail(@PathVariable Long id) {
        Goods goods = goodsService.getDetail(id);
        if (goods != null) {
            goodsService.incrementViewCount(id);
            browseHistoryService.addHistory(id);
        }
        return Result.success(goods);
    }

    @ApiOperation("发布商品")
    @PostMapping("/publish")
    public Result<Void> publish(@RequestBody Goods goods) {
        goodsService.publish(goods);
        return Result.success();
    }

    @ApiOperation("我的商品")
    @GetMapping("/my")
    public Result<IPage<Goods>> myGoods(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Goods> page = goodsService.getMyGoods(pageNum, pageSize);
        return Result.success(page);
    }

    @ApiOperation("推荐商品")
    @GetMapping("/recommend")
    public Result<List<Goods>> recommend(@RequestParam Long userId, @RequestParam(defaultValue = "6") Integer limit) {
        List<Goods> goods = goodsService.getRecommendGoods(userId, limit);
        return Result.success(goods);
    }
}
