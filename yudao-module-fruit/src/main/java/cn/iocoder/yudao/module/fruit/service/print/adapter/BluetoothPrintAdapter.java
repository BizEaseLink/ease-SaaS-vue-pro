package cn.iocoder.yudao.module.fruit.service.print.adapter;

import org.springframework.stereotype.Component;

/**
 * 蓝牙热敏打印适配器（占位）
 *
 * 实际出纸由前端 Web Bluetooth / 原生桥把标签画布按 203/300dpi 转成位图，
 * 再按 TSPL / CPCL / ESC / ZPL / PPLB 指令发往所选蓝牙打印机；
 * 后端仅负责冻结模板与数据快照并审计记录。
 */
@Component
public class BluetoothPrintAdapter implements LabelPrintAdapter {

    @Override
    public String getType() {
        return "BLUETOOTH";
    }

    @Override
    public void print(String templateSnapshot, String dataSnapshot, int copies) {
        if (templateSnapshot == null || dataSnapshot == null || copies <= 0) {
            throw new IllegalArgumentException("蓝牙热敏打印快照不完整");
        }
    }

}
