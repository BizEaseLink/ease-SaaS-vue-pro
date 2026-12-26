package cn.iocoder.yudao.module.fruit.service.print.adapter;

import org.springframework.stereotype.Component;

/**
 * 浏览器打印适配器（默认，BE-8.3）
 *
 * 实际出纸由前端浏览器/本地打印桥完成，后端冻结模板与数据快照供审计复现。
 */
@Component
public class BrowserPrintAdapter implements LabelPrintAdapter {

    @Override
    public String getType() {
        return "BROWSER";
    }

    @Override
    public void print(String templateSnapshot, String dataSnapshot, int copies) {
        // 浏览器打印由前端 window.print 触发；此处仅作适配层占位，校验快照非空
        if (templateSnapshot == null || dataSnapshot == null || copies <= 0) {
            throw new IllegalArgumentException("浏览器打印快照不完整");
        }
    }

}
