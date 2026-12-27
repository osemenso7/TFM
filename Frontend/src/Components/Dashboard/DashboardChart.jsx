import { ResponsiveContainer, PieChart, Pie, Label, Tooltip } from 'recharts';
import DashboardChartTooltip from './DashboardChartTooltip';
import * as ChartUtils from '../../Utils/ChartUtils';
import * as TableUtils from '../../Utils/TableUtils';

import '../../Styles/Dashboard/DashboardChart.css';

const DashboardChart = ({ 
    imports,
    categories,
    categoriesMarked
}) => {

    const chartData = ChartUtils.getChartData(imports, categories, categoriesMarked);
    const balance = TableUtils.getGlobalTotal(imports, categoriesMarked);
    const data = chartData.length > 0 ? chartData : [{ amount: 1, fill: '#d0d0d0' }];

    return (
        <div className="dashboard__chart">
            <div className="chart__donut">
                <ResponsiveContainer>
                    <PieChart>
                        <Pie className="chart__pie" data={data} dataKey="amount" nameKey="name" innerRadius="55%" outerRadius="90%" minAngle={3}>
                            <Label className={`chart__balance balance--${Math.sign(balance)}`} position="center" value={`${balance.toFixed(2)} €`}/>
                        </Pie>

                        {chartData.length > 0 && (
                            <Tooltip
                                content={<DashboardChartTooltip/>}
                            />
                        )}
                    </PieChart>
                </ResponsiveContainer>
            </div>

            {chartData.length > 0 && (
                <div className="chart__legend">
                    {chartData.map(category => (
                        <div key={category.id} className="legend__item">
                            <span
                                className="item__color"
                                style={{ backgroundColor: category.fill }}
                            />
                            <span>{category.name}</span>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default DashboardChart;