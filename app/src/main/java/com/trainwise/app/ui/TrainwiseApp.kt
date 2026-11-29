package com.trainwise.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trainwise.app.data.AppRepository
import com.trainwise.app.domain.Planner
import com.trainwise.app.domain.WorkoutAnalyzer
import com.trainwise.app.model.*
import java.time.LocalDate
import java.util.UUID
import kotlin.math.roundToInt

private enum class Screen(val label:String,val glyph:String){
    TODAY("Главная","home"), WEEK("План","calendar"), ANALYSIS("Активности","activity"),
    PROGRESS("Прогресс","chart"), SETTINGS("Настройки","settings"),
    CHECKIN("Самочувствие","heart"), GOALS("Тренировочный блок","calendar"),
    RACES("Забеги","flag"), DATA("Данные Garmin","download")
}
private class Controller(private val repo:AppRepository){
    var state by mutableStateOf(repo.load()); private set
    fun update(v:AppState){state=v;repo.save(v)}
    fun importSnapshot(raw:String){state=repo.importSnapshot(raw)}
    fun clearSnapshot(){state=repo.clearSnapshot()}
}
@Composable fun TrainwiseApp(){
    val context=LocalContext.current
    val c=remember{Controller(AppRepository(context))}
    var screenName by rememberSaveable{mutableStateOf(Screen.TODAY.name)}
    var selectedWorkout by rememberSaveable{mutableStateOf<String?>(null)}
    var returnScreen by rememberSaveable{mutableStateOf(Screen.TODAY.name)}
    var settingsReturn by rememberSaveable{mutableStateOf(Screen.TODAY.name)}
    val screen=Screen.valueOf(screenName)
    val tabs=listOf(Screen.TODAY,Screen.WEEK,Screen.ANALYSIS,Screen.PROGRESS)
    val detail=screen==Screen.ANALYSIS && selectedWorkout!=null
    val topLevel=screen in tabs && !detail
    fun navigate(s:Screen){screenName=s.name;selectedWorkout=null}
    fun open(s:Screen){if(s==Screen.SETTINGS) settingsReturn=screenName;returnScreen=screenName;navigate(s)}
    fun back(){
        if(detail) selectedWorkout=null
        else if(screen==Screen.SETTINGS) navigate(Screen.valueOf(settingsReturn))
        else navigate(Screen.valueOf(returnScreen))
    }
    BackHandler(enabled=!topLevel){back()}
    Scaffold(
        containerColor=MaterialTheme.colorScheme.background,
        topBar={
            Surface(color=MaterialTheme.colorScheme.background){
                Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min=60.dp).padding(horizontal=18.dp),
                    verticalAlignment=Alignment.CenterVertically){
                    if(!topLevel) IconButton(onClick={back()}){SportIcon("back",MaterialTheme.colorScheme.onSurface)}
                    else if(screen==Screen.TODAY) SportIcon("brand",MaterialTheme.colorScheme.primary,Modifier.size(28.dp))
                    Text(if(detail)"Тренировка" else if(screen==Screen.TODAY)"Trainwise" else screen.label,
                        style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f).padding(start=if(screen==Screen.TODAY)8.dp else 0.dp))
                    if(topLevel) IconButton(onClick={open(Screen.SETTINGS)}){SportIcon("settings",MaterialTheme.colorScheme.onSurface)}
                }
            }
        },
        bottomBar={if(topLevel) NavigationBar(containerColor=MaterialTheme.colorScheme.surface,tonalElevation=0.dp){
            tabs.forEach { tab -> NavigationBarItem(selected=screen==tab,onClick={navigate(tab)},
                icon={SportIcon(tab.glyph,if(screen==tab)MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)},
                label={Text(tab.label,style=MaterialTheme.typography.labelSmall)},alwaysShowLabel=true,
                colors=NavigationBarItemDefaults.colors(indicatorColor=MaterialTheme.colorScheme.primaryContainer,
                    selectedTextColor=MaterialTheme.colorScheme.primary,unselectedTextColor=MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }}
    ){pad->Box(Modifier.padding(pad).fillMaxSize()){
        when(screen){
            Screen.TODAY->HomeDashboard(c.state,{open(Screen.CHECKIN)},{navigate(Screen.WEEK)},{open(Screen.DATA)},{id->navigate(Screen.ANALYSIS);selectedWorkout=id})
            Screen.WEEK->PlanDashboard(c.state,{open(Screen.GOALS)},{open(Screen.RACES)})
            Screen.ANALYSIS->ActivityDashboard(c.state,selectedWorkout,{selectedWorkout=it},{open(Screen.DATA)})
            Screen.PROGRESS->ProgressDashboard(c.state,{open(Screen.DATA)})
            Screen.SETTINGS->SettingsDashboard(c.state,{open(Screen.DATA)},{open(Screen.GOALS)},{open(Screen.RACES)})
            Screen.CHECKIN->CheckInScreen(c.state){c.update(c.state.copy(checkIn=it));navigate(Screen.valueOf(returnScreen));Toast.makeText(context,"Check-in сохранён",Toast.LENGTH_SHORT).show()}
            Screen.GOALS->GoalsScreen(c.state){c.update(it);Toast.makeText(context,"Настройки сохранены",Toast.LENGTH_SHORT).show()}
            Screen.RACES->RacesScreen(c.state,{c.update(c.state.copy(races=c.state.races+it))},{id->c.update(c.state.copy(races=c.state.races.filterNot{it.id==id}))})
            Screen.DATA->DataScreen(c)
        }
    }}
}
@Composable private fun CardBox(title:String,content:@Composable ColumnScope.()->Unit){
    Panel { Text(title,style=MaterialTheme.typography.titleLarge);content() }
}
@Composable private fun CheckInScreen(s:AppState,onSave:(CheckIn)->Unit){
    var fatigue by remember(s.checkIn){mutableFloatStateOf(s.checkIn.fatigue.toFloat())};var legs by remember(s.checkIn){mutableFloatStateOf(s.checkIn.legs.toFloat())};var pain by remember(s.checkIn){mutableFloatStateOf(s.checkIn.pain.toFloat())};var mot by remember(s.checkIn){mutableFloatStateOf(s.checkIn.motivation.toFloat())};var note by remember(s.checkIn){mutableStateOf(s.checkIn.note)}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){CardBox("Быстрый check-in"){
        SliderRow("Усталость",fatigue,1f..5f){fatigue=it};SliderRow("Тяжесть ног",legs,1f..5f){legs=it};SliderRow("Боль",pain,0f..10f){pain=it};SliderRow("Желание тренироваться",mot,1f..5f){mot=it};OutlinedTextField(note,{note=it},label={Text("Заметка")},modifier=Modifier.fillMaxWidth());Button(onClick={onSave(CheckIn(fatigue.roundToInt(),legs.roundToInt(),pain.roundToInt(),mot.roundToInt(),note))}){Text("Сохранить")}
    }}
}
@Composable private fun SliderRow(label:String,v:Float,range:ClosedFloatingPointRange<Float>,on:(Float)->Unit){Text("$label: ${v.roundToInt()}");Slider(value=v,onValueChange=on,valueRange=range,steps=((range.endInclusive-range.start).toInt()-1).coerceAtLeast(0))}
@Composable private fun GoalsScreen(s:AppState,onSave:(AppState)->Unit){
    var volume by remember(s.trainingBlock){mutableFloatStateOf(s.trainingBlock.weeklyVolumePct.toFloat())};var minRun by remember(s.trainingBlock){mutableStateOf(s.trainingBlock.minRunMinutes.toString())};var longRun by remember(s.trainingBlock){mutableStateOf(s.trainingBlock.longRunMinutes.toString())};var bike by remember(s.trainingBlock){mutableStateOf(s.trainingBlock.bikeGear)}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){CardBox("Текущий тренировочный блок"){
        Text("Объём этой недели: ${volume.roundToInt()}%",fontWeight=FontWeight.Bold);Slider(value=volume,onValueChange={volume=it},valueRange=40f..100f,steps=11);OutlinedTextField(minRun,{minRun=it.filter(Char::isDigit)},label={Text("Минимальная длительность бега, мин")},modifier=Modifier.fillMaxWidth());OutlinedTextField(longRun,{longRun=it.filter(Char::isDigit)},label={Text("Текущий длительный, мин")},modifier=Modifier.fillMaxWidth());Row(verticalAlignment=Alignment.CenterVertically){Checkbox(bike,{bike=it});Text("Есть одежда для велотренировок")};Button(onClick={val b=s.trainingBlock.copy(weeklyVolumePct=volume.roundToInt(),minRunMinutes=(minRun.toIntOrNull()?:30).coerceIn(15,90),longRunMinutes=(longRun.toIntOrNull()?:75).coerceIn(60,110),bikeGear=bike);onSave(s.copy(trainingBlock=b))}){Text("Сохранить блок")}
    };CardBox("Правила"){Text("Понедельник — отдых. Четверг — силовая без отказа. Длительный ≥60 мин при достаточном восстановлении. Базовый блок — без интервалов и темпа.")}}
}
@Composable private fun RacesScreen(s:AppState,onAdd:(Race)->Unit,onDelete:(String)->Unit){
    var name by remember{mutableStateOf("")};var date by remember{mutableStateOf("")};var dist by remember{mutableStateOf("")};var priority by remember{mutableStateOf("B")}
    LazyColumn(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        item{CardBox("Добавить забег"){OutlinedTextField(name,{name=it},label={Text("Название")},modifier=Modifier.fillMaxWidth());OutlinedTextField(date,{date=it},label={Text("Дата YYYY-MM-DD")},modifier=Modifier.fillMaxWidth());OutlinedTextField(dist,{dist=it},label={Text("Дистанция, км")},modifier=Modifier.fillMaxWidth());Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("A","B","C").forEach{p->FilterChip(selected=priority==p,onClick={priority=p},label={Text(p)})}};Button(enabled=name.isNotBlank()&&runCatching{LocalDate.parse(date)}.isSuccess&&(dist.toDoubleOrNull()?:0.0)>0,onClick={onAdd(Race(UUID.randomUUID().toString(),name,date,dist,"road",priority));name="";date="";dist=""}){Text("Добавить")}}}
        items(s.races.sortedBy{it.date}){r->CardBox(r.name){Text("${r.date} · ${r.distance} км · приоритет ${r.priority}");if(r.target.isNotBlank())Text(r.target,style=MaterialTheme.typography.bodySmall);TextButton(onClick={onDelete(r.id)}){Text("Удалить")}}}
    }
}
@Composable private fun DataScreen(c:Controller){
    val context=LocalContext.current
    var status by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){ uri ->
        if(uri!=null){
            status=runCatching {
                val raw=context.contentResolver.openInputStream(uri)?.use { input ->
                    val bytes=java.io.ByteArrayOutputStream()
                    val buffer=ByteArray(8192)
                    while(true){
                        val count=input.read(buffer)
                        if(count<0) break
                        require(bytes.size()+count<=2_000_000)
                        bytes.write(buffer,0,count)
                    }
                    bytes.toString("UTF-8")
                } ?: error("Could not open file")
                c.importSnapshot(raw)
                "Импортировано: ${c.state.workouts.size} тренировок, ${c.state.daily.size} дней."
            }.getOrElse{"Не удалось импортировать файл. Проверь формат и дату. Предыдущий снимок сохранён."}
        }
    }
    if(confirmClear) AlertDialog(onDismissRequest={confirmClear=false},title={Text("Удалить снимок Garmin?")},
        text={Text("Тренировки и показатели восстановления из импорта будут удалены. Цели, настройки и забеги сохранятся.")},
        confirmButton={TextButton(onClick={confirmClear=false;runCatching{c.clearSnapshot()}.onSuccess{status="Снимок удалён."}.onFailure{status="Не удалось удалить снимок."}}){Text("Удалить")}},
        dismissButton={TextButton(onClick={confirmClear=false}){Text("Отмена")}})
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        CardBox("Garmin · offline"){
            Text(if(c.state.snapshotDate==null)"Нет импортированных данных" else "Снимок до ${c.state.snapshotDate}")
            Text("${c.state.workouts.size} тренировок · ${c.state.daily.size} дней")
            Text("Прямая синхронизация пока не подключена. Импорт хранится только на устройстве.")
            Button(onClick={picker.launch(arrayOf("application/json","text/plain","application/octet-stream","*/*"))},modifier=Modifier.fillMaxWidth()){Text("Импортировать JSON Garmin")}
            if(c.state.snapshotDate!=null)TextButton(onClick={confirmClear=true}){Text("Удалить импортированные данные")}
            if(status.isNotBlank())Text(status)
            if(c.state.snapshotDate!=null)Text("Insights derived in part from Garmin device-sourced data.",style=MaterialTheme.typography.labelSmall)
        }
        CardBox("Версия"){Text("Trainwise Android 0.17.0");Text("Clean Athletic · светлая и тёмная темы")}
    }
}
