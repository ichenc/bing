package com.wdbyte.bing.html;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.wdbyte.bing.BingFileUtils;
import com.wdbyte.bing.Images;

/**
 * 批量生成 Apple 风格的壁纸归档页面.
 *
 * @author niulang
 * @date 2022/07/31
 */
public class WebSiteGenerator {

    public static void main(String[] args) throws IOException {
        List<Images> bingImages = loadImages();
        Map<String, List<Images>> monthMap = BingFileUtils.convertImgListToMonthMap(bingImages);
        WebSiteGenerator generator = new WebSiteGenerator();
        generator.htmlGeneratorIndex(bingImages, monthMap);
        generator.htmlGeneratorMonth(monthMap);
    }

    public void htmlGenerator() throws IOException {
        List<Images> bingImages = loadImages();
        Map<String, List<Images>> monthMap = BingFileUtils.convertImgListToMonthMap(bingImages);
        htmlGeneratorIndex(bingImages, monthMap);
        htmlGeneratorMonth(monthMap);
    }

    private static List<Images> loadImages() throws IOException {
        List<Images> images = BingFileUtils.readBing();
        return images.stream().filter(img -> img.getUrl() != null).collect(Collectors.toList());
    }

    public void htmlGeneratorIndex(List<Images> bingImages, Map<String, List<Images>> monthMap) throws IOException {
        HtmlFileUtils.writeIndexHtml(render(bingImages, monthMap, null));
    }

    public void htmlGeneratorMonth(Map<String, List<Images>> monthMap) throws IOException {
        List<Images> allImages = new ArrayList<>();
        monthMap.values().forEach(allImages::addAll);
        for (String month : monthMap.keySet()) {
            HtmlFileUtils.writeMonthHtml(month, render(allImages, monthMap, month));
        }
    }

    /**
     * 渲染页面：只内嵌当前月份数据，其他月份在归档区通过链接跳转。
     */
    private String render(List<Images> allImages, Map<String, List<Images>> monthMap, String month) throws IOException {
        String page = HtmlFileUtils.readIndexTemplateFile();
        List<Images> pageImages = month == null ? allImages : monthMap.get(month);
        Images head = pageImages.get(0);
        String currentMonth = head.getDate().substring(0, 7);

        JSONObject payload = new JSONObject(true);
        payload.put("months", new ArrayList<String>(monthMap.keySet()));
        payload.put("total", allImages.size());
        payload.put("currentMonth", currentMonth);

        JSONArray cards = new JSONArray();
        for (Images image : monthMap.get(currentMonth)) {
            JSONObject item = new JSONObject(true);
            item.put("date", image.getDate());
            item.put("desc", image.getDesc());
            item.put("url", image.getUrl());
            cards.add(item);
        }
        JSONObject items = new JSONObject(true);
        items.put(currentMonth, cards);
        payload.put("items", items);

        String title = month == null
            ? "必应壁纸 | Bing Wallpaper"
            : "必应壁纸 " + month + " | Bing Wallpaper";

        String heroSrc;
        String heroSrcset;
        String url = head.getUrl();
        if (url.startsWith("https://cdn.bimg.cc/") || url.startsWith("https://bing.ee123.net/")) {
            heroSrc = url;
            heroSrcset = "";
        } else {
            heroSrc = withParams(url, "pid=hp&w=1200");
            StringBuilder set = new StringBuilder();
            for (int w : new int[] {800, 1200, 2000}) {
                if (set.length() > 0) {
                    set.append(", ");
                }
                set.append(withParams(url, "pid=hp&w=" + w)).append(' ').append(w).append('w');
            }
            heroSrcset = set.toString();
        }

        return page
            .replace(HtmlConstant.VAR_DATA_JSON,
                JSON.toJSONString(payload, SerializerFeature.BrowserCompatible))
            .replace(HtmlConstant.VAR_HERO_IMG, escapeHtml(heroSrc))
            .replace(HtmlConstant.VAR_HERO_SRCSET, escapeHtml(heroSrcset))
            .replace(HtmlConstant.VAR_PAGE_TITLE, escapeHtml(title))
            .replace(HtmlConstant.VAR_PAGE_DESC, escapeHtml(head.getDesc()));
    }

    private static String withParams(String url, String params) {
        return url + (url.contains("?") ? "&" : "?") + params;
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}
