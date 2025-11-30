package com.argus.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Transaction {
    @JsonProperty("user_id")
    public String userId;
    public Double amount;
    public String merchant;
    public String location;

    @Override
    public String toString() {
        return String.format("Transaction[User=%s, Amount=$%.2f, Merchant=%s]", userId, amount, merchant);
    }
}