package cn.granitech.web.controller;

import cn.granitech.business.service.CategoryWashSuggestionService;
import cn.granitech.business.service.CrudService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 品种洗涤建议控制器
 *
 * @Author Yjr
 * @Date 2025/8/14 16:59
 */
@RestController
@RequestMapping("/categoryWashSuggestion")
public class CategoryWashSuggestionController {
    @Autowired
    private CategoryWashSuggestionService categoryWashSuggestionService;
    @Autowired
    private CrudService crudService;

    /**
     * 根据品类ID获取品类洗涤建议
     * @param categoryId
     * @return
     */
    @GetMapping("/getWashSuggestionByCategoryId")
    public ResponseBean<List<Map<String, Object>>> getWashSuggestionByCategoryId(String categoryId) {
        return ResponseHelper.ok(categoryWashSuggestionService.getWashSuggestionByCategoryId(categoryId));
    }


    /**
     * 批量添加品类洗涤建议
     * @param map 添加数据
     * @return
     */
    @PostMapping("/batchAddCategoryWashSuggestion")
    public ResponseBean<List<Map<String, Object>>> batchAddCategoryWashSuggestion(@RequestBody Map<String,Object> map) {
        categoryWashSuggestionService.batchAddCategoryWashSuggestion(map);
        return ResponseHelper.ok();
    }
}
