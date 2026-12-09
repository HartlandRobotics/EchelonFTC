package org.hartlandrobotics.echelonFTC.charts.events;

import android.app.Application;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;

import org.hartlandrobotics.echelonFTC.R;
import org.hartlandrobotics.echelonFTC.charts.TeamData;
import org.hartlandrobotics.echelonFTC.database.repositories.MatchResultRepo;
import org.hartlandrobotics.echelonFTC.ftcapi.status.FtcApiStatus;
import org.hartlandrobotics.echelonFTC.utilities.TeamDataUtilities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ChartAverageScoringElementsFragment extends TeamNumberFragment {
    private static final String TAG = "ChartAggScoringElementsFragment";

    private BarChart scoringElementsChart;
    private ListView teamNumberListView;
    private ListNumberAdapter teamListAdapter;

    public ChartAverageScoringElementsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chart_agg_scoing_elements, container, false);

        Application application = this.requireActivity().getApplication();
        FtcApiStatus apiStatus = new FtcApiStatus(application);
        String currentEvent = apiStatus.getEventKey();


        long start = System.nanoTime();
        MatchResultRepo matchResultRepo = new MatchResultRepo(application);
        matchResultRepo.getMatchResultsByEvent(currentEvent).observe(getViewLifecycleOwner(), matchResults -> {
            allTeamData = TeamDataUtilities.toTeamDataList(matchResults);

            setupFragment();
            drawFragment();
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        scoringElementsChart = view.findViewById(R.id.agg_scoring_elements_chart);
        teamNumberListView = view.findViewById(R.id.team_list);

        if (allTeamData != null) {
            setupFragment();
            drawFragment();
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (allTeamData != null) {
            Log.i("ChartAveragePointsFragment", "drawing fragments");
            drawFragment();
            scoringElementsChart.invalidate();
        }

    }

    public void setupFragment() {
        if (teamListAdapter == null) {
            teamListAdapter = new ListNumberAdapter(allTeamData);
            teamNumberListView.setAdapter(teamListAdapter);
            teamNumberListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Log.i(TAG, "onItemClick");
                    Log.i(TAG, "View Item Click: " + view.getClass().getName());
                }
            });
        }

        if (this.allTeamData == null) return;
        Set<Integer> invisibleTeams = TeamDataUtilities.invisibleTeamNumbers(this.requireActivity());

        List<TeamData> visibleTeamsSortedByScoringElements = this.allTeamData
                .stream()
                .filter(teamData -> !invisibleTeams.contains(teamData.getTeamNumber()))
                .sorted(Comparator.comparingDouble((
                        teamData -> ( (double)(
                                ((TeamData)teamData).getItem1Counts() +
                                        ((TeamData)teamData).getItem2Counts())
                                / ((TeamData)teamData).getSize()
                        )
                        )
                ).reversed())
                .collect(Collectors.toList());


        XAxis xLabels = scoringElementsChart.getXAxis();
        xLabels.setAxisMinimum(0);
        xLabels.setDrawLabels(true);
        xLabels.setLabelCount(visibleTeamsSortedByScoringElements.size());
        xLabels.setLabelRotationAngle(-90);
        xLabels.setCenterAxisLabels(true);
        xLabels.setPosition(XAxis.XAxisPosition.BOTTOM);
        xLabels.setValueFormatter((value, axis) -> {
            int val = Math.min(Math.max(0, (int) Math.floor(value)), visibleTeamsSortedByScoringElements.size() - 1);
            String label = String.valueOf(visibleTeamsSortedByScoringElements.get(val).getTeamNumber());
            //Log.e("CHARTLABEL", String.valueOf(val) + "-" +  String.valueOf(label));
            return label;
        });

        ArrayList<BarEntry> yVals1 = new ArrayList<BarEntry>();

        for (int teamIndex = 0; teamIndex < visibleTeamsSortedByScoringElements.size(); teamIndex++) {
            TeamData teamData = visibleTeamsSortedByScoringElements.get(teamIndex);
            yVals1.add(new BarEntry(0.5f + teamIndex,
                    new float[]{
                            (float) teamData.getItem1Counts() /teamData.getSize(),
                            (float) teamData.getItem2Counts() /teamData.getSize()
            }
            ));
        }

        BarDataSet set1;

        if (scoringElementsChart.getData() != null &&
                scoringElementsChart.getData().getDataSetCount() > 0) {
            set1 = (BarDataSet) scoringElementsChart.getData().getDataSetByIndex(0);
            set1.setValues(yVals1);
            scoringElementsChart.getData().notifyDataChanged();
            scoringElementsChart.notifyDataSetChanged();
        } else {
            set1 = new BarDataSet(yVals1, "");
            set1.setDrawIcons(false);
            set1.setColors(getChartColors());
            set1.setStackLabels(new String[]{"Item 1", "Item 2"});

            ArrayList<IBarDataSet> dataSets = new ArrayList<IBarDataSet>();
            dataSets.add(set1);

            BarData barData = new BarData(dataSets);
            barData.setValueFormatter((value, entry, dataSetIndex, viewPortHandler) -> String.valueOf(value));
            barData.setValueTextColor(Color.WHITE);

            scoringElementsChart.setData(barData);
            barData.setDrawValues(false);
        }

        scoringElementsChart.setFitBars(true);
        scoringElementsChart.invalidate();

    }

    private int[] getChartColors() {
        return new int[]{Color.RED, Color.YELLOW};
    }

    public void drawFragment() {
        if (this.allTeamData == null) return;

        // list of team numbers
        List<TeamData> teamsSortedByNumber = this.allTeamData
                .stream()
                .sorted(Comparator.comparingInt(TeamData::getTeamNumber))
                .collect(Collectors.toList());

        if (teamListAdapter == null) return;

        // team scores
        scoringElementsChart.getDescription().setEnabled(false);
        scoringElementsChart.setPinchZoom(false);
        scoringElementsChart.setTouchEnabled(false);
        scoringElementsChart.setDrawGridBackground(false);
        scoringElementsChart.setDrawBarShadow(false);

        scoringElementsChart.setDrawValueAboveBar(false);
        scoringElementsChart.setHighlightFullBarEnabled(false);

        // change the position of the y-labels
        YAxis leftAxis = scoringElementsChart.getAxisLeft();
        leftAxis.setValueFormatter((value, axis) -> {
            return String.valueOf(value);
        });
        leftAxis.setAxisMinimum(0f);
        scoringElementsChart.getAxisRight().setEnabled(false);

        Legend l = scoringElementsChart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setFormSize(8f);
        l.setFormToTextSpace(4f);
        l.setXEntrySpace(6f);

        scoringElementsChart.invalidate();
    }
}
