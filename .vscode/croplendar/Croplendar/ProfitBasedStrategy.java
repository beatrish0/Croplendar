import java.time.Month;

/** Ranks by estimated profit, weighted by how well the crop matches the plot. */
public class ProfitBasedStrategy implements RecommendationStrategy {
    @Override
    public double score(Crop crop, Plot plot, Month month) {
        return crop.estimatedProfit(plot) * crop.computeMatchScore(plot, month) / 100.0;
    }

    @Override
    public String getName() { return "Profit-based"; }
}
