package com.stockpulse.events;

import com.stockpulse.entities.Product;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryLowEvent {
    private Product product;
    private String triggerReason;
}