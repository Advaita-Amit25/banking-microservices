package com.nagarro.springbatch.config;

import com.nagarro.springbatch.domain.Food;
import org.springframework.batch.item.ItemProcessor;

public class FoodProcessor implements ItemProcessor<Food,Food> {

    @Override
    public Food process(Food food) throws Exception {
//        Any Logic we Can Implement
        return food;
    }
}
