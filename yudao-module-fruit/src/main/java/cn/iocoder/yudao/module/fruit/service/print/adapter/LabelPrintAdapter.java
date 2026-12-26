package cn.iocoder.yudao.module.fruit.service.print.adapter;

/**
 * 打印适配层接口（BE-8.3 / V2 §12.5）
 *
 * 浏览器打印（默认）/ 厂商 SDK / 设备指令可替换，避免硬绑某厂商云或驱动。
 *
 * @author team-lead
 */
public interface LabelPrintAdapter {

    /**
     * 适配器类型标识（BROWSER / SDK / COMMAND）
     */
    String getType();

    /**
     * 执行打印投递。浏览器适配器由前端 window.print 完成实际出纸，后端仅负责记录快照。
     *
     * @param templateSnapshot 冻结的模板 JSON 快照
     * @param dataSnapshot     注入后的打印数据快照
     * @param copies           打印份数
     */
    void print(String templateSnapshot, String dataSnapshot, int copies);

}
