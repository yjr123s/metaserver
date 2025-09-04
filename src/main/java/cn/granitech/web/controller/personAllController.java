package cn.granitech.web.controller;
import cn.granitech.business.service.personSumService;
import cn.granitech.util.ResponseHelper;
import cn.granitech.web.pojo.ResponseBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/person")
public class personAllController {
    @Autowired
    private personSumService personSumService;

    @PostMapping("/sum")
    public ResponseBean<Map<String, Object>>sum(@RequestBody Map<String,Object>dataMap){
        return ResponseHelper.ok(personSumService.sum(dataMap));

    }
    @PostMapping("/Statistics")
    public ResponseBean<Map<String, Object>>getSimplifiedGroupedStatistics(@RequestBody Map<String,Object>dataMap){
        return ResponseHelper.ok(personSumService.getSimplifiedGroupedStatistics(dataMap));

    }
    @PostMapping("/years")
    public ResponseBean<Map<String, Object>>getStatistics(@RequestBody Map<String,Object>dataMap){
        return ResponseHelper.ok(personSumService.getStatistics(dataMap));

    }

}
