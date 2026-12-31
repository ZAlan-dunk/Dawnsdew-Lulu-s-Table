package com.dawns.tingstable.util;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class ShoppingCategorizerTest {
    @Test
    public void groupsIngredientsByShelfInStableOrder() {
        Map<String, List<String>> grouped = ShoppingCategorizer.group(Arrays.asList(
                "猪里脊", "上海青", "鸡蛋", "干辣椒", "鲈鱼", "花生米"
        ));

        assertEquals(Arrays.asList("时蔬", "肉禽", "水鲜", "蛋豆", "调料", "其他"),
                Arrays.asList(grouped.keySet().toArray(new String[0])));
        assertEquals(Arrays.asList("上海青"), grouped.get("时蔬"));
        assertEquals(Arrays.asList("干辣椒"), grouped.get("调料"));
    }
}
