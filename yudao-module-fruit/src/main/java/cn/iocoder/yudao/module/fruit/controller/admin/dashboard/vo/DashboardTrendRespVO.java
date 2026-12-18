package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理后台 - 经营看板趋势 Response VO
 *
 * <p>返回按时间升序的时间桶列表，每个桶含 x 轴标签、桶标识与金额。
 * 趋势为聚合口径，空桶金额补 0，前端直接渲染。
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板趋势 Response VO")
@Data
public class DashboardTrendRespVO {

    @Schema(description = "趋势桶列表（按时间升序）")
    private List<Bucket> list = new ArrayList<>();

    @Schema(description = "时间桶")
    @Data
    public static class Bucket {

        @Schema(description = "x轴标签", example = "2026-12-01")
        private String label;

        @Schema(description = "桶标识（day=YYYY-MM-DD，month=YYYY-MM）", example = "2026-12-01")
        private String date;

        @Schema(description = "金额（元）")
        private BigDecimal amount;

        public Bucket() {
        }

        public Bucket(String label, String date, BigDecimal amount) {
            this.label = label;
            this.date = date;
            this.amount = amount;
        }

    }

}
