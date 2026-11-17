package model;

/** Day offsets and intervals for fertilizer and pest inspection. */
public record TaskRules(int firstFertilizerDay, int fertilizerInterval, int pestInterval) {}
