package com.example.garage.inventory;

public interface Inventory {
	Long occupy(Long spotId);   // null means first free spot
    void release(Long spotId);
}
