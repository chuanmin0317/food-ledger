package com.example.foodledger.model.repository;

import androidx.annotation.Nullable;

import com.example.foodledger.model.entity.Meal;

import java.time.LocalDate;
import java.util.List;

/** 同步資料存取介面。請在背景執行緒呼叫並處理儲存錯誤。 */
public interface MealRepository {
    /** 依餐點 ID 新增或更新，整餐與品項在同一筆交易儲存。 */
    void save(Meal meal);

    /** 找不到對應的餐點時回傳 null。 */
    @Nullable
    Meal findById(String id);

    /** 依本地日期查詢餐點，較晚的餐點排前面。 */
    List<Meal> findByDate(LocalDate date);

    /** 刪除餐點及其品項。找不到 ID 時無須處理。 */
    void delete(String id);
}
