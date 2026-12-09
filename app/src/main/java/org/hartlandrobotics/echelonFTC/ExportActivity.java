package org.hartlandrobotics.echelonFTC;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.lifecycle.ViewModelProvider;

import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.hartlandrobotics.echelonFTC.configuration.AdminSettings;
import org.hartlandrobotics.echelonFTC.configuration.AdminSettingsProvider;
import org.hartlandrobotics.echelonFTC.database.entities.MatchResult;
import org.hartlandrobotics.echelonFTC.database.entities.MatchResultWithTeamMatch;
import org.hartlandrobotics.echelonFTC.database.entities.PitScout;
import org.hartlandrobotics.echelonFTC.models.MatchResultViewModel;
import org.hartlandrobotics.echelonFTC.models.PitScoutViewModel;
import org.hartlandrobotics.echelonFTC.ftcapi.status.*;
import org.hartlandrobotics.echelonFTC.utilities.FileUtilities;
import org.hartlandrobotics.echelonFTC.utilities.RoleUtilities;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ExportActivity extends EchelonActivity {

    private Button exportToTableaButton;
    private Button exportCaptainMatchResultsButton;
    private Button exportRed1MatchResultsButton;
    private Button exportRed2MatchResultsButton;
    private Button exportBlue1MatchResultsButton;
    private Button exportBlue2MatchResultsButton;
    private Button exportPitScoutResultsButton;
    private Button importCSVMatchButton;

    private MatchResultViewModel matchResultViewModel;

    private boolean isRed1;
    private boolean isRed2;

    private boolean isBlue1;
    private boolean isBlue2;
    AdminSettings adminSettings;
    String role;
    String alliance = "grey";

    public static void launch(Context context) {
        Intent intent = new Intent(context, ExportActivity.class);
        context.startActivity(intent);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export);
        setupToolbar("Export Data");

        adminSettings = AdminSettingsProvider.getAdminSettings(this);
        role = adminSettings.getDeviceRole();
        isRed1 = role.equalsIgnoreCase("Red1");
        isRed2 = role.equalsIgnoreCase("Red2");
        isBlue1 = role.equalsIgnoreCase("Blue1");
        isBlue2 = role.equalsIgnoreCase("Blue2");
        alliance = role.contains("red") ? "red" : "blue";



        matchResultViewModel = new ViewModelProvider(this).get(MatchResultViewModel.class);

        exportCaptainMatchResultsButton = findViewById(R.id.exportCaptainMatchResults);
        exportCaptainMatchResultsButton.setVisibility(RoleUtilities.isAdminTablet(role) ? View.VISIBLE: View.GONE);


        exportToTableaButton = findViewById(R.id.exportToTableu);


        exportRed1MatchResultsButton = findViewById(R.id.exportRed1MatchResults);
        exportRed1MatchResultsButton.setVisibility(isRed1 ? View.VISIBLE : View.GONE);

        exportRed2MatchResultsButton = findViewById(R.id.exportRed2MatchResults);
        exportRed2MatchResultsButton.setVisibility(isRed2 ? View.VISIBLE : View.GONE);

        exportBlue1MatchResultsButton = findViewById(R.id.exportBlue1MatchResults);
        exportBlue1MatchResultsButton.setVisibility(isBlue1 ? View.VISIBLE : View.GONE);

        exportBlue2MatchResultsButton = findViewById(R.id.exportBlue2MatchResults);
        exportBlue2MatchResultsButton.setVisibility(isBlue2 ? View.VISIBLE : View.GONE);




        //exportMatchResults();
        setupExportCSVButton();
        exportPitScoutResultsButton = findViewById(R.id.exportPitScouting);
        //exportPitScoutResults();
        importCSVMatchButton = findViewById(R.id.importMatchCSV);
        setupCSVImportButton();

    }

    public void exportMatchResults(String fileName) throws RuntimeException {
        Context appContext = getApplicationContext();
        FtcApiStatus apiStatus = new FtcApiStatus(appContext);
        File externalFilesDir = getFilePathForMatch();
        externalFilesDir.mkdirs();
        MatchResultViewModel matchResultViewModel = new MatchResultViewModel(getApplication());
        File file = new File(externalFilesDir, fileName);

        matchResultViewModel.getMatchResultsWithTeamMatchByEvent(apiStatus.getEventKey()).observe(this, matchResults -> {

            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                String header = "Match_Result_Key,Event_Key,Match_Key,Team_Key,has_been_synced,alliance"
                        + ",AutoFlag1 ,AutoFlag2, AutoFlag3, AutoFlag4, AutoFlag5"
                        + ",AutoInt6 ,AutoInt7 ,AutoInt8 ,AutoInt9 ,AutoInt10"
                        + ",AutoString"
                        + ",TeleOpFlag1,TeleOpFlag2,TeleOpFlag3, TeleOpFlag4, TeleOpFlag5"
                        + ",TeleOpInt6,TeleOpInt7,TeleOpInt8, TeleOpInt9, TeleOpInt10, TeleOpInt11, TeleOpInt12"
                        + ",TeleOpString"
                        + ",EndFlag1,EndFlag2,EndFlag3,EndFlag4, EndInt6, EndInt7, EndInt8"
                        + ",DefensesCount, Contribution, AdditionalNotes\n";
                outputStream.write(header.getBytes());
                for (MatchResultWithTeamMatch matchResultWithTeamMatch : matchResults) {

                    MatchResult mr = matchResultWithTeamMatch.matchResult;
                    //Match m = matchResultWithTeamMatch.match;
                    //Team t = matchResultWithTeamMatch.team;
                    mr.setAlliance(alliance);

                    List<String> dataForFile = new ArrayList<>();
                    dataForFile.add(mr.getMatchResultKey());
                    dataForFile.add(mr.getEventKey());
                    dataForFile.add(mr.getMatchKey());
                    dataForFile.add(mr.getTeamKey());
                    dataForFile.add(String.valueOf(mr.getHasBeenSynced()));
                    //dataForFile.add(String.valueOf(m.getMatchName()));
                    //dataForFile.add(String.valueOf(t.getTeamNumber()));
                    dataForFile.add(String.valueOf(mr.getAlliance()));

                    dataForFile.add(String.valueOf(mr.getAutoFlag1()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag2()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag3()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag4()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag5()));

                    dataForFile.add(String.valueOf(mr.getAutoInt6()));
                    dataForFile.add(String.valueOf(mr.getAutoInt7()));
                    dataForFile.add(String.valueOf(mr.getAutoInt8()));
                    dataForFile.add(String.valueOf(mr.getAutoInt9()));
                    dataForFile.add(String.valueOf(mr.getAutoInt10()));

                    dataForFile.add("");
                    dataForFile.add(String.valueOf(mr.getTeleOpFlag1()));
                    dataForFile.add(String.valueOf(mr.getTeleOpFlag2()));
                    dataForFile.add(String.valueOf(mr.getTeleOpFlag3()));
                    dataForFile.add(String.valueOf(mr.getTeleOpFlag4()));
                    dataForFile.add(String.valueOf(mr.getTeleOpFlag5()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt6()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt7()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt8()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt9()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt10()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt11()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt12()));
                    dataForFile.add("");

                    dataForFile.add(String.valueOf(mr.getEndFlag1()));
                    dataForFile.add(String.valueOf(mr.getEndFlag2()));
                    dataForFile.add(String.valueOf(mr.getEndFlag3()));
                    dataForFile.add(String.valueOf(mr.getEndFlag4()));
                    dataForFile.add(String.valueOf(mr.getEndInt6()));
                    dataForFile.add(String.valueOf(mr.getEndInt7()));
                    dataForFile.add(String.valueOf(mr.getEndInt8()));

                    dataForFile.add(String.valueOf(mr.getDefenseCount()));
                    dataForFile.add(String.valueOf(mr.getContribution()));
                    boolean isAdditionalNotesBlank = StringUtils.isAllBlank(mr.getAdditionalNotes().trim());
                    dataForFile.add(StringEscapeUtils.escapeCsv(isAdditionalNotesBlank ? "  " : mr.getAdditionalNotes().trim()));
                    //dataForFile.add("test");//(mr.getAdditionalNotes());

                    String outputString = dataForFile.stream().collect(Collectors.joining(",")) + "\n";
                    outputStream.write(outputString.getBytes());
                }
                outputStream.close();
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        });
    }

    public void exportMatchResultsToTableu(String fileName) throws RuntimeException {
        Context appContext = getApplicationContext();
        FtcApiStatus apiStatus = new FtcApiStatus(appContext);
        File externalFilesDir = getFilePathForMatch();
        externalFilesDir.mkdirs();
        MatchResultViewModel matchResultViewModel = new MatchResultViewModel(getApplication());
        File file = new File(externalFilesDir, fileName);

        matchResultViewModel.getMatchResultsWithTeamMatchByEvent(apiStatus.getEventKey()).observe(this, matchResults -> {

            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                String header = "Match_Result_Key,Event_Key,Match_Key,Team_Key,has_been_synced,alliance"
                        + ",Auto_Leave ,Auto_NotUsed1, Auto_NotUsed2, Auto_NotUsed3, Auto_NotUsed4"
                        + ",Auto_Artifact_Classified ,Auto_Artifact_Overflow ,Auto_Motif ,Auto_Pattern ,Auto_Missed"
                        + ",TeleOp_Artifact_Classified,TeleOp_Artifact_Overflow,TeleOp_Artifact_Depot, TeleOp_Pattern, TeleOp_Missed"
                        + ",End_BaseReturnString, End_Base_TwoBots,End_NotUsed1,End_NotUsed2,End_NotUsed3, End_BaseReturn"
                        + ",Contribution"
                        + ",AdditionalNotes, DefensesCount\n";
                outputStream.write(header.getBytes());
                for (MatchResultWithTeamMatch matchResultWithTeamMatch : matchResults) {

                    MatchResult mr = matchResultWithTeamMatch.matchResult;
                    //Match m = matchResultWithTeamMatch.match;
                    //Team t = matchResultWithTeamMatch.team;

                    List<String> dataForFile = new ArrayList<>();
                    dataForFile.add(mr.getMatchResultKey());
                    dataForFile.add(mr.getEventKey());
                    dataForFile.add(mr.getMatchKey());
                    dataForFile.add(mr.getTeamKey());
                    dataForFile.add(String.valueOf(mr.getHasBeenSynced()));
                    //dataForFile.add(String.valueOf(m.getMatchName()));
                    //dataForFile.add(String.valueOf(t.getTeamNumber()));
                    dataForFile.add(mr.getAlliance());

                    dataForFile.add(String.valueOf(mr.getAutoFlag1()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag2()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag3()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag4()));
                    dataForFile.add(String.valueOf(mr.getAutoFlag5()));

                    dataForFile.add(String.valueOf(mr.getAutoInt6()));
                    dataForFile.add(String.valueOf(mr.getAutoInt7()));
                    dataForFile.add(String.valueOf(mr.getAutoInt8()));
                    //dataForFile.add(String.valueOf(mr.getAutoInt9()));
                    int autoPattern = mr.getAutoInt9();
                    if(autoPattern == 0){
                        dataForFile.add("GPP");
                    }else if(autoPattern==1){
                        dataForFile.add("PGP");
                    }else if(autoPattern==2) {
                        dataForFile.add("PPG");
                    }else{
                        dataForFile.add("not 0:1:2");
                    }
                    dataForFile.add(String.valueOf(mr.getAutoInt10()));

                    dataForFile.add(String.valueOf(mr.getTeleOpInt6()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt7()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt8()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt9()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt10()));
                    dataForFile.add(String.valueOf(mr.getTeleOpInt11()));

                    int endBaseReturn = mr.getEndInt6();
                    if(endBaseReturn == 0){
                        dataForFile.add("none");
                    }else if(endBaseReturn==1){
                        dataForFile.add("partial");
                    }else if(endBaseReturn==2) {
                        dataForFile.add("full");
                    }else{
                        dataForFile.add("not 0:1:2");
                    }
                    dataForFile.add(String.valueOf(mr.getEndFlag1()));
                    dataForFile.add(String.valueOf(mr.getEndFlag2()));
                    dataForFile.add(String.valueOf(mr.getEndFlag3()));
                    dataForFile.add(String.valueOf(mr.getEndFlag4()));
                    dataForFile.add(String.valueOf(mr.getEndInt6()));

                    dataForFile.add(String.valueOf(mr.getContribution()));

                    dataForFile.add(StringEscapeUtils.escapeCsv(mr.getAdditionalNotes().trim()));
                    //dataForFile.add("test");//(mr.getAdditionalNotes());
                    dataForFile.add(String.valueOf(mr.getDefenseCount()));

                    String outputString = dataForFile.stream().collect(Collectors.joining(",")) + "\n";
                    outputStream.write(outputString.getBytes());
                }
                outputStream.close();
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        });
    }

    public void setupExportCSVButton() {

        exportCaptainMatchResultsButton.setOnClickListener((view) -> {
            try {
                exportMatchResults("matchResultsCaptain.csv");
                Toast.makeText(this, "export Matches: ", Toast.LENGTH_LONG).show();

            } catch (RuntimeException e) {
                String message = e.getLocalizedMessage();
                Toast.makeText(this, "export Matches error: " + message, Toast.LENGTH_LONG).show();
            }
        });
        exportToTableaButton.setOnClickListener((view) -> {
            try {
                exportMatchResultsToTableu("matchResultsTableu.csv");
                Toast.makeText(this, "export Matches: ", Toast.LENGTH_LONG).show();

            } catch (RuntimeException e) {
                String message = e.getLocalizedMessage();
                Toast.makeText(this, "export Matches error: " + message, Toast.LENGTH_LONG).show();
            }
        });
        exportRed1MatchResultsButton.setOnClickListener((view) -> {
            try {
                exportMatchResults("matchResultsRed1.csv");
                Toast.makeText(this, "export Matches: " + "matchResultsRed1", Toast.LENGTH_LONG).show();

            } catch (RuntimeException e) {
                String message = e.getLocalizedMessage();
                Toast.makeText(this, "export Matches error: " + message, Toast.LENGTH_LONG).show();
            }
        });
        exportRed2MatchResultsButton.setOnClickListener((view) -> {
            try {
                exportMatchResults("matchResultsRed2.csv");
                Toast.makeText(this, "export Matches: " + "matchResultsRed2", Toast.LENGTH_LONG).show();

            } catch (RuntimeException e) {
                String message = e.getLocalizedMessage();
                Toast.makeText(this, "export Matches error: " + message, Toast.LENGTH_LONG).show();
            }
        });
        exportBlue1MatchResultsButton.setOnClickListener((view) -> {
            try {
                exportMatchResults("matchResultsBlue1.csv");
                Toast.makeText(this, "export Matches: " + "matchResultsBlue1", Toast.LENGTH_LONG).show();

            } catch (RuntimeException e) {
                String message = e.getLocalizedMessage();
                Toast.makeText(this, "export Matches error: " + message, Toast.LENGTH_LONG).show();
            }
        });
        exportBlue2MatchResultsButton.setOnClickListener((view) -> {
            try {
                exportMatchResults("matchResultsBlue2.csv");
                Toast.makeText(this, "export Matches: " + "matchResultsBlue2", Toast.LENGTH_LONG).show();

            } catch (RuntimeException e) {
                String message = e.getLocalizedMessage();
                Toast.makeText(this, "export Matches error: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    public void exportPitScoutResults() {
        exportPitScoutResultsButton.setOnClickListener((view) -> {
            Context appContext = getApplicationContext();
            FtcApiStatus apiStatus = new FtcApiStatus(appContext);
            File externalFilesDir = getFilePathForPitScout();
            externalFilesDir.mkdirs();
            String path = externalFilesDir.getAbsolutePath();
            File[] files = getFilePathsForPitScout();
            PitScoutViewModel pitScoutViewModel = new PitScoutViewModel(getApplication());
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy_MM_dd_HH_mm");
            Date date = new Date();
            String dateForFile = dateFormat.format(date);
            String fileName = "PitScout_Data_" + dateForFile + ".csv";
            File file = new File(externalFilesDir, fileName);

            pitScoutViewModel.getPitScoutByEvent(apiStatus.getEventKey()).observe(this, pitScoutResults -> {
                try {
                    FileOutputStream outputStream = new FileOutputStream(file);
                    String header = "Team_Key" +
                            ",Has_Autonomous,Help_With_Auto,Coding_Language,Shoots_Auto,Percent_Auto_Shots,Balls_Picked_Or_Shot_Auto" +
                            ",Can_Shoot,Shooting_Accuracy,Preferred_Goal,Can_Play_Defense" +
                            ",Can_Robot_Hang,Highest_Hang_Bar,Hang_Time,Preferred_Hanging_Spot,Side_Swing" +
                            ",Driver_Experience,Operator_Experience,Human_Player_Accuracy,Extra_Notes\n";
                    outputStream.write(header.getBytes());
                    for (PitScout ps : pitScoutResults) {
                        List<String> psData = new ArrayList<>();
                        psData.add(ps.getTeamKey());
                        psData.add(String.valueOf(ps.getHasAutonomous()));

                        psData.add(String.valueOf(ps.getEndHangTime()));

                        psData.add(ps.getExtraNotes());
                        String outputString = psData.stream().collect(Collectors.joining(",")) + "\n";
                        outputStream.write(outputString.getBytes());
                    }
                    outputStream.close();

                    Toast.makeText(this, "export Pit Scout: ", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Log.e("In Catch for Pit Scout", "Exception trying to export pitscout data", e);
                    String message = e.getLocalizedMessage();
                    Toast.makeText(this, "export Pit Scout error: " + message, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void importCSVMatches() throws IOException {
        File importPath = getImportPath();
        String[] filePaths = {"matchResultsRed1.csv", "matchResultsRed2.csv", "matchResultsBlue1.csv", "matchResultsBlue2.csv", "matchResultsCaptain.csv", "matchResultsCaptain2.csv"};
        for (String fileName : filePaths) {
            File newFile = new File(importPath.getAbsolutePath().concat("/" + fileName));
            if(!newFile.exists()){
                continue;
            }
            Stream<String> lines = Files.lines(newFile.toPath());
            List<String> inputLines = lines.collect(Collectors.toList());

            for (int lineIndex = 1; lineIndex < inputLines.size(); lineIndex++) {
                String currentLine = inputLines.get(lineIndex);
                String[] columns = currentLine.split(",");
                //String header = "Event_Key,Match_Key,Team_Key"
                Log.i("ExportActivity",currentLine);
                int len = columns.length;
                String header = "Match_Result_Key, Event_Key,Match_Key,Team_Key,has_been_synced,alliance"
                        + ",AutoFlag1 ,AutoFlag2, AutoFlag3, AutoFlag4, AutoFlag5"
                        + ",AutoInt6 ,AutoInt7 ,AutoInt8 ,AutoInt9 ,AutoInt10"
                        + ",AutoString11,"
                        + ",TeleOpFlag1,TeleOpFlag2,TeleOpFlag3, TeleOpFlag4, TeleOpFlag5"
                        + ",TeleOpInt6,TeleOpInt7,TeleOpInt8, TeleOpInt9, TeleOpInt10, TeleOp11, TeleOp12"
                        + ",TeleOpString6"
                        + ",EndFlag1,EndFlag2,EndFlag3,EndFlag4, EndInt6, EndInt7, EndInt8"
                        //+ ",DefensesCount,Match_Result_Key"
                        + ",Defenses"
                        + ",Contribution"
                        + ", AdditionalNotes\n";

                String matchResultKey = columns[0];
                String eventKey = columns[1];
                String matchKey = columns[2];
                String teamKey = columns[3];
                String has_been_synced = columns[4];
                String alliance = columns[5];

                String AutoFlag1 = columns[6];
                String AutoFlag2 = columns[7];
                String AutoFlag3 = columns[8];
                String AutoFlag4 = columns[9];
                String AutoFlag5 = columns[10];

                String AutoInt6 = columns[11];
                String AutoInt7 = columns[12];
                String AutoInt8 = columns[13];
                String AutoInt9 = columns[14];
                String AutoInt10 = columns[15];

                String AutoString11 = columns[16];

                String TeleOpFlag1 = columns[17];
                String TeleOpFlag2 = columns[18];
                String TeleOpFlag3 = columns[19];
                String TeleOpFlag4 = columns[20];
                String TeleOpFlag5 = columns[21];
                String TeleOpInt6 = columns[22];
                String TeleOpInt7 = columns[23];
                String TeleOpInt8 = columns[24];
                String TeleOpInt9 = columns[25];
                String TeleOpInt10 = columns[26];
                String TeleOpInt11 = columns[27];
                String TeleOpInt12 = columns[28];
                String TeleOpString6 = columns[29];

                String EndFlag1 = columns[30];
                String EndFlag2 = columns[31];
                String EndFlag3 = columns[32];
                String EndFlag4 = columns[33];
                String EndInt6 = columns[34];
                String EndInt7 = columns[35];
                String EndInt8 = columns[36];


                String teleDef = columns[37];
                //String matchResultKey = columns[26];
                String Contribution = columns[38];
                String AdditionalNotes = StringEscapeUtils.unescapeCsv(columns[39]);

                MatchResult matchResult = new MatchResult(
                        matchResultKey,
                        eventKey,
                        matchKey,
                        teamKey,
                        false,
                        alliance,

                        AutoFlag1.equalsIgnoreCase("true"),
                        AutoFlag2.equalsIgnoreCase("true"),
                        AutoFlag3.equalsIgnoreCase("true"),
                        AutoFlag4.equalsIgnoreCase("true"),
                        AutoFlag5.equalsIgnoreCase("true"),

                        Integer.parseInt(AutoInt6),
                        Integer.parseInt(AutoInt7),
                        Integer.parseInt(AutoInt8),
                        Integer.parseInt(AutoInt9),
                        Integer.parseInt(AutoInt10),

                        AutoString11,

                        TeleOpFlag1.equalsIgnoreCase("true"),
                        TeleOpFlag2.equalsIgnoreCase("true"),
                        TeleOpFlag3.equalsIgnoreCase("true"),
                        TeleOpFlag4.equalsIgnoreCase("true"),
                        TeleOpFlag5.equalsIgnoreCase("true"),

                        Integer.parseInt(TeleOpInt6),
                        Integer.parseInt(TeleOpInt7),
                        Integer.parseInt(TeleOpInt8),
                        Integer.parseInt(TeleOpInt9),
                        Integer.parseInt(TeleOpInt10),
                        Integer.parseInt(TeleOpInt11),
                        Integer.parseInt(TeleOpInt12),
                        TeleOpString6,

                        EndFlag1.equalsIgnoreCase("true"),
                        EndFlag2.equalsIgnoreCase("true"),
                        EndFlag3.equalsIgnoreCase("true"),
                        EndFlag4.equalsIgnoreCase("true"),
                        Integer.parseInt(EndInt6),
                        Integer.parseInt(EndInt7),
                        Integer.parseInt(EndInt8),

                        AdditionalNotes,
                        //,
                        Integer.parseInt(teleDef),
                        Integer.parseInt(Contribution)
                );
                matchResultViewModel.upsert(matchResult);
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void setupCSVImportButton() {
        importCSVMatchButton.setOnClickListener(v -> {
            try {
                importCSVMatches();
                Log.e("under setupCSVImportButton", "imported match results");
                Toast.makeText(this, "imported matches", Toast.LENGTH_LONG).show();
            } catch (Exception E) {
                E.printStackTrace();
            }
        });
    }

    public File getImportPath() {
        return FileUtilities.ensureDirectory(getApplicationContext(),  "transfer");
    }

    private File[] getFilePathsForMatch() {
        return getFilePathForMatch().listFiles();
    }

    private File getFilePathForMatch() {

        return FileUtilities.ensureDirectory(getApplicationContext(), "transfer");
    }

    private File[] getFilePathsForPitScout() {
        return getFilePathForPitScout().listFiles();
    }

    private File getFilePathForPitScout() {
        return FileUtilities.ensureDirectory(getApplicationContext(), "pitscout_data");
    }
}