package com.dawns.tingstable.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shared ingredient-to-shelf categorization for both Pantry and Shopping List. */
public final class ShoppingCategorizer {
    private static final List<String> SHELVES = Arrays.asList(
            "时蔬", "肉禽", "水鲜", "蛋豆", "谷物", "水果", "调料", "其他"
    );

    private ShoppingCategorizer() { }

    public static List<String> shelves() {
        return SHELVES;
    }

    public static String categoryFor(String name) {
        String value = name == null ? "" : name;
        if (containsAny(value, "猪", "牛", "羊", "鸡翅", "鸡胸", "鸡肉", "鸭", "鹅", "排骨", "肉")) return "肉禽";
        if (containsAny(value, "鱼", "虾", "蟹", "贝", "紫菜", "海带", "鱿鱼")) return "水鲜";
        if (containsAny(value, "蛋", "豆腐", "豆干", "豆皮", "牛奶", "奶酪", "酸奶")) return "蛋豆";
        if (containsAny(value, "大米", "米饭", "小米", "糯米", "黑米", "糙米", "面条", "面粉", "挂面", "馒头", "饼", "燕麦")) return "谷物";
        if (containsAny(value, "油", "盐", "糖", "醋", "酱", "料酒", "花椒", "辣椒", "豆瓣")) return "调料";
        if (containsAny(value, "苹果", "香蕉", "橙", "梨", "葡萄", "桃", "莓", "水果")) return "水果";
        if (containsAny(value, "菜", "上海青", "西兰花", "木耳", "豆芽", "莲藕", "藕", "瓜", "椒", "菇", "菌", "笋", "葱", "姜", "蒜", "土豆", "番茄", "西红柿", "萝卜", "茄子", "南瓜")) return "时蔬";
        return "其他";
    }

    public static Map<String, List<String>> group(List<String> items) {
        Map<String, List<String>> staged = new LinkedHashMap<>();
        for (String shelf : SHELVES) staged.put(shelf, new ArrayList<>());
        if (items != null) {
            for (String item : items) {
                if (item == null || item.trim().isEmpty()) continue;
                String clean = item.trim();
                staged.computeIfAbsent(categoryFor(clean), ignored -> new ArrayList<>()).add(clean);
            }
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : staged.entrySet()) {
            if (!entry.getValue().isEmpty()) result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) if (value.contains(needle)) return true;
        return false;
    }
}
