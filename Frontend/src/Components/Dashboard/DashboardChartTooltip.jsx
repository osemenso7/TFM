import '../../Styles/Dashboard/DashboardChartTooltip.css';

const DashboardChartTooltip = ({ active, payload }) => {
    if (!active || !payload?.length) return null;

    const category = payload[0].payload;

    return (
        <div className="chart__tooltip">
            <span className="tooltip__category">{category.name}</span>
            <span>{category.percentage.toFixed(2)} %</span>
        </div>
    );
};

export default DashboardChartTooltip;