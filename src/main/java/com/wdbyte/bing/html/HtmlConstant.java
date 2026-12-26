package com.wdbyte.bing.html;

/**
 * Apple 风格页面模板中的占位符。
 *
 * @author niulang
 * @date 2022/08/18
 */
public final class HtmlConstant {

    /** 页面数据：月份列表、总数、当前月份及当前月份壁纸。 */
    public static final String VAR_DATA_JSON = "__DATA_JSON__";

    /** 页面标题。 */
    public static final String VAR_PAGE_TITLE = "__PAGE_TITLE__";

    /** meta description。 */
    public static final String VAR_PAGE_DESC = "__PAGE_DESC__";

    /** 首屏图默认地址（HTML 静态预加载）。 */
    public static final String VAR_HERO_IMG = "__HERO_IMG__";

    /** 首屏图响应式 srcset。 */
    public static final String VAR_HERO_SRCSET = "__HERO_SRCSET__";

    private HtmlConstant() {
    }
}
