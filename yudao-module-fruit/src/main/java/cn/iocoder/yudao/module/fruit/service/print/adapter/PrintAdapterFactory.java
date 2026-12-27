package cn.iocoder.yudao.module.fruit.service.print.adapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PRINT_ADAPTER_UNSUPPORTED;

/**
 * 打印适配器工厂（BE-8.3）：按 fruit.print.adapter 选择实现，可平滑替换厂商 SDK / 设备指令
 */
@Component
public class PrintAdapterFactory {

    @Value("${fruit.print.adapter:BROWSER}")
    private String adapterType;

    @Resource
    private List<LabelPrintAdapter> adapters;

    public LabelPrintAdapter getAdapter() {
        return getAdapter(adapterType);
    }

    public LabelPrintAdapter getAdapter(String type) {
        String normalized = type == null || type.trim().isEmpty()
                ? "BROWSER" : type.trim().toUpperCase();
        if (adapters != null) {
            for (LabelPrintAdapter adapter : adapters) {
                if (normalized.equals(adapter.getType())) {
                    return adapter;
                }
            }
        }
        throw exception(PRINT_ADAPTER_UNSUPPORTED, normalized);
    }

}
