package com.example.foodledger.model.entity;

/** 單項營養目標的進度。target 為 null 表示未設定。 */
public final class GoalProgress {
    private final Double target;
    private final double consumed;
    private final Double remaining;
    private final Double exceeded;

    public GoalProgress(Double target, double consumed, Double remaining, Double exceeded) {
        this.target = target;
        this.consumed = consumed;
        this.remaining = remaining;
        this.exceeded = exceeded;
    }

    public Double getTarget() {
        return target;
    }

    public double getConsumed() {
        return consumed;
    }

    public Double getRemaining() {
        return remaining;
    }

    public Double getExceeded() {
        return exceeded;
    }

    public boolean isEnabled() {
        return target != null;
    }
}
