package com.trainwise.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trainwise.app.domain.Planner
import com.trainwise.app.domain.WorkoutAnalyzer
import com.trainwise.app.model.*
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

private val ru=Locale("ru")
private fun dateLabel(d:LocalDate)=d.format(DateTimeFormatter.ofPattern("d MMM",ru))
private fun dateLabel(d:String)=runCatching{dateLabel(LocalDate.parse(d))}.getOrDefault(d)
private fun num(n:Double,d:Int=1)=String.format(ru,"%.${d}f",n)
private fun minutes(n:Double)=n.roundToInt().let{if(it>=60)"${it/60} ч ${it%60} мин" else "$it мин"}
private fun kind(type:String)=when(type){"run"->"Бег";"strength"->"Силовая";"tennis"->"Теннис";"yoga"->"Йога";"bike"->"Вело";"swim"->"Плавание";else->"Другое"}
private fun sport(type:String)=when(type){"run"->"run";"strength"->"strength";"tennis"->"tennis";"bike"->"bike";else->"activity"}
private fun plannedSport(p:PlannedSession)=when{p.type.startsWith("Бег")||p.type=="Трейл"->"run";p.type=="Силовая"->"strength";p.type.startsWith("Вело")->"bike";else->"rest"}
private fun weekStart(d:LocalDate)=d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
private fun AppState.weekWorkouts(start:LocalDate)=workouts.filter{it.date>=start.toString()&&it.date<=start.plusDays(6).toString()}
private fun List<Workout>.runKm()=filter{it.type=="run"}.sumOf{it.distanceKm?:0.0}

@Composable internal fun SportIcon(name:String,color:Color,modifier:Modifier=Modifier.size(24.dp)){
    val description=when(name){"settings"->"Настройки";"back"->"Назад";"chevron"->"Открыть";else->null}
    Canvas(if(description!=null)modifier.semantics{contentDescription=description} else modifier){
        val u=size.minDimension/24f
        fun line(x:Float,y:Float,x2:Float,y2:Float){drawLine(color,Offset(x*u,y*u),Offset(x2*u,y2*u),1.8f*u,StrokeCap.Round)}
        fun path(vararg coords:Float,close:Boolean=false){
            val p=Path();p.moveTo(coords[0]*u,coords[1]*u)
            for(i in 2 until coords.size step 2)p.lineTo(coords[i]*u,coords[i+1]*u)
            if(close)p.close()
            drawPath(p,color,style=Stroke(1.8f*u,cap=StrokeCap.Round))
        }
        fun circle(x:Float,y:Float,r:Float){drawCircle(color,r*u,Offset(x*u,y*u),style=Stroke(1.8f*u))}
        when(name){
            "home"->{path(3f,11f,12f,3f,21f,11f);path(5f,10f,5f,21f,10f,21f,10f,15f,14f,15f,14f,21f,19f,21f,19f,10f)}
            "calendar"->{drawRoundRect(color,Offset(3*u,5*u),Size(18*u,16*u),androidx.compose.ui.geometry.CornerRadius(3*u),style=Stroke(1.8f*u));line(3f,10f,21f,10f);line(8f,3f,8f,7f);line(16f,3f,16f,7f);line(8f,15f,10f,15f);line(14f,15f,16f,15f)}
            "chart"->{line(3f,20f,21f,20f);line(6f,16f,6f,12f);line(12f,16f,12f,7f);line(18f,16f,18f,3f)}
            "settings"->{line(4f,6f,20f,6f);line(4f,12f,20f,12f);line(4f,18f,20f,18f);drawCircle(color,2.5f*u,Offset(9*u,6*u));drawCircle(color,2.5f*u,Offset(16*u,12*u));drawCircle(color,2.5f*u,Offset(8*u,18*u))}
            "back"->{path(13f,5f,6f,12f,13f,19f);line(6f,12f,21f,12f)}
            "chevron"->path(9f,6f,15f,12f,9f,18f)
            "run"->{circle(15f,4f,2f);path(7f,10f,11f,7f,15f,10f,19f,10f);path(13f,9f,10f,14f,15f,16f,17f,21f);path(10f,14f,7f,19f,3f,19f)}
            "strength"->{line(3f,12f,21f,12f);line(5f,7f,5f,17f);line(8f,5f,8f,19f);line(16f,5f,16f,19f);line(19f,7f,19f,17f)}
            "bike"->{circle(5f,16f,4f);circle(19f,16f,4f);path(5f,16f,10f,8f,14f,16f,5f,16f);path(14f,16f,17f,6f,19f,16f);line(8f,8f,12f,8f);line(16f,6f,20f,6f)}
            "tennis"->{circle(14f,8f,6f);line(10f,13f,4f,20f);line(11f,5f,17f,11f);line(11f,11f,17f,5f)}
            "rest"->{circle(12f,12f,8f);line(10f,8f,10f,16f);line(14f,8f,14f,16f)}
            "flag"->{line(5f,3f,5f,21f);path(5f,4f,19f,4f,16f,9f,19f,14f,5f,14f)}
            "download"->{line(12f,3f,12f,15f);path(7f,10f,12f,15f,17f,10f);path(4f,16f,4f,21f,20f,21f,20f,16f)}
            "heart"->{path(2f,12f,6f,12f,9f,6f,13f,18f,16f,12f,22f,12f)}
            "brand"->{path(2f,19f,10f,5f,14f,12f,18f,5f,22f,12f);line(7f,19f,22f,19f)}
            else->path(2f,12f,6f,12f,9f,5f,13f,19f,17f,10f,22f,10f)
        }
    }
}
@Composable internal fun Panel(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){
    Surface(modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
    }
}
@Composable private fun SmallLabel(text:String){Text(text,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)}
@Composable private fun Section(text:String,action:String?=null,onClick:()->Unit={}){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Text(text,style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f))
        if(action!=null)TextButton(onClick=onClick){Text(action)}
    }
}
@Composable private fun Value(label:String,value:String,modifier:Modifier=Modifier,sub:String?=null){
    Column(modifier,verticalArrangement=Arrangement.spacedBy(3.dp)){
        SmallLabel(label);Text(value,style=MaterialTheme.typography.headlineMedium)
        if(sub!=null)SmallLabel(sub)
    }
}
@Composable private fun GlyphTile(glyph:String,accent:Boolean=false){
    Box(Modifier.size(44.dp).background(if(accent)MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center){
        SportIcon(glyph,if(accent)MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
@Composable private fun Source(s:AppState){
    if(s.snapshotDate!=null)Text("Garmin · данные до ${dateLabel(s.snapshotDate)} · офлайн\nInsights derived in part from Garmin device-sourced data.",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
}
@Composable private fun EmptyData(onImport:()->Unit){
    Panel{Text("Добавь свои тренировки",style=MaterialTheme.typography.titleLarge);Text("Импорт Garmin JSON откроет историю, показатели восстановления и графики. Данные остаются на телефоне.");Button(onClick=onImport,modifier=Modifier.fillMaxWidth()){Text("Импорт Garmin")}}
}
@Composable private fun WorkoutRow(w:Workout,onClick:()->Unit){
    Row(Modifier.fillMaxWidth().clickable(onClick=onClick).padding(vertical=10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
        GlyphTile(sport(w.type),w.type=="strength")
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
            Text(w.title,style=MaterialTheme.typography.titleMedium,maxLines=2,overflow=TextOverflow.Ellipsis)
            SmallLabel(kind(w.type)+" · "+minutes(w.minutes)+(w.avgPace?.takeIf{w.type=="run"}?.let{" · $it"}?:""))
        }
        Column(horizontalAlignment=Alignment.End){
            Text(if(w.type=="run"&&w.distanceKm!=null)num(w.distanceKm,2)+" км" else minutes(w.minutes),style=MaterialTheme.typography.titleMedium)
            if(w.avgHr!=null)SmallLabel("${w.avgHr} уд/мин")
        }
        SportIcon("chevron",MaterialTheme.colorScheme.onSurfaceVariant,Modifier.size(16.dp))
    }
}
@Composable internal fun HomeDashboard(s:AppState,onCheck:()->Unit,onPlan:()->Unit,onImport:()->Unit,onWorkout:(String)->Unit){
    val now=LocalDate.now()
    val plan=Planner.plan(s,now);val p=plan.first{it.date==now};val score=Planner.recoveryScore(s).takeIf{s.snapshotDate==now.toString()}
    val day=s.daily.lastOrNull();val actual=s.weekWorkouts(weekStart(now));val estimate=Planner.weeklyKmRange(s,plan).third
    val done=actual.filter{it.date==now.toString()}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        item{Column(verticalArrangement=Arrangement.spacedBy(4.dp)){SmallLabel(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM",ru)).replaceFirstChar{it.uppercase()});Text("Твой тренировочный день",style=MaterialTheme.typography.headlineLarge)}}
        item{
            Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.primaryContainer,contentColor=MaterialTheme.colorScheme.onPrimaryContainer){
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){SportIcon(plannedSport(p),MaterialTheme.colorScheme.onPrimaryContainer,Modifier.size(28.dp));Spacer(Modifier.width(10.dp));Text("СЕГОДНЯ ПО ПЛАНУ",style=MaterialTheme.typography.labelMedium)}
                    Text(p.title,style=MaterialTheme.typography.headlineLarge)
                    Text(p.durationLabel,style=MaterialTheme.typography.displaySmall)
                    Text(p.intensity,style=MaterialTheme.typography.titleMedium)
                    Text(p.purpose,style=MaterialTheme.typography.bodyMedium)
                    if(done.isNotEmpty())Text("Сегодня записано: ${done.size} трен.",style=MaterialTheme.typography.labelMedium)
                    Button(onClick=onPlan,modifier=Modifier.fillMaxWidth()){Text("Открыть план недели")}
                }
            }
        }
        item{Panel{
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)){
                val ring=MaterialTheme.colorScheme.primary;val track=MaterialTheme.colorScheme.surfaceVariant
                Box(Modifier.size(100.dp),contentAlignment=Alignment.Center){
                    Canvas(Modifier.fillMaxSize()){val stroke=Stroke(8.dp.toPx(),cap=StrokeCap.Round);val inset=stroke.width/2;val area=Size(size.width-2*inset,size.height-2*inset);drawArc(track,0f,360f,false,Offset(inset,inset),area,style=stroke);if(score!=null)drawArc(ring,-90f,score*3.6f,false,Offset(inset,inset),area,style=stroke)}
                    Column(horizontalAlignment=Alignment.CenterHorizontally){Text(score?.toString()?:"—",style=MaterialTheme.typography.headlineLarge);SmallLabel("из 100")}
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Text("Готовность",style=MaterialTheme.typography.titleLarge)
                    Text(when{score==null->"Нет свежей полной оценки";score>=75->"Восстановление достаточное";score>=55->"Лёгкая работа";else->"Снизить нагрузку"},style=MaterialTheme.typography.titleMedium)
                    SmallLabel("Оценка приложения, не Garmin Training Readiness")
                }
            }
            OutlinedButton(onClick=onCheck,modifier=Modifier.fillMaxWidth()){Text("Отметить самочувствие")}
        }}
        item{Section("Восстановление")}
        if(day==null)item{EmptyData(onImport)} else item{
            Panel{
                SmallLabel("${dateLabel(day.date)} · Garmin"+if(day.partial)" · неполный день" else "")
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("HRV",day.hrv?.let{"$it мс"}?:"—",Modifier.weight(1f));Value("Пульс покоя",day.restingHr?.let{"$it"}?:"—",Modifier.weight(1f),"уд/мин")}
                HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("Сон",day.sleepSeconds?.let{num(it/3600.0)+" ч"}?:"—",Modifier.weight(1f),day.sleepScore?.let{"Оценка $it/100"});Value("Body Battery max",day.bodyBatteryHigh?.toString()?:"—",Modifier.weight(1f),day.bodyBatterySample?.let{"Последнее: $it"})}
                day.bodyBatterySampleLocal?.let{SmallLabel("Последнее измерение: $it")}
            }
        }
        item{Panel{
            Section("Бег за неделю","План",onPlan)
            Row(horizontalArrangement=Arrangement.spacedBy(16.dp)){Value("Факт",if(s.snapshotDate==null)"—" else num(actual.runKm(),2)+" км",Modifier.weight(1f));Value("План ≈",num(estimate)+" км",Modifier.weight(1f))}
            if(s.snapshotDate!=null&&estimate>0)LinearProgressIndicator(progress={(actual.runKm()/estimate).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=MaterialTheme.colorScheme.primary,trackColor=MaterialTheme.colorScheme.surfaceVariant)
            SmallLabel("План — оценка, не обязательная цель по темпу.")
        }}
        if(s.workouts.isNotEmpty())item{Section("Последняя тренировка");Panel{WorkoutRow(s.workouts.first()){onWorkout(s.workouts.first().id)}}}
        item{Source(s)}
    }
}
@Composable internal fun PlanDashboard(s:AppState,onBlock:()->Unit,onRaces:()->Unit){
    val now=LocalDate.now();val plan=Planner.plan(s,now);val start=plan.first().date;val actual=s.weekWorkouts(start);val estimate=Planner.weeklyKmRange(s,plan)
    var chosen by rememberSaveable{mutableStateOf(now.toString())}
    val p=plan.find{it.date.toString()==chosen}?:plan.first{it.date==now}
    val nextRace=s.races.filter{it.date>=now.toString()}.minByOrNull{it.date}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        item{Text("${dateLabel(start)} — ${dateLabel(start.plusDays(6))}",style=MaterialTheme.typography.headlineLarge);SmallLabel("Текущий недельный план · пересчитывается по готовности")}
        item{Panel{
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("Бег · план ≈",num(estimate.third)+" км",Modifier.weight(1f));Value("Бег · факт",if(s.snapshotDate==null)"—" else num(actual.runKm(),2)+" км",Modifier.weight(1f))}
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                plan.forEach{d->
                    val selected=d.date==p.date
                    val hasActual=actual.any{it.date==d.date.toString()}
                    Column(Modifier.weight(1f).background(if(selected)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,RoundedCornerShape(12.dp)).clickable{chosen=d.date.toString()}.padding(vertical=9.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
                        SmallLabel(d.date.format(DateTimeFormatter.ofPattern("EE",ru)))
                        Text(d.date.dayOfMonth.toString(),style=MaterialTheme.typography.titleMedium)
                        Box(Modifier.size(5.dp).background(if(hasActual)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,RoundedCornerShape(4.dp)))
                    }
                }
            }
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){GlyphTile(plannedSport(p));Column(Modifier.weight(1f)){SmallLabel(dateLabel(p.date));Text(p.title,style=MaterialTheme.typography.titleLarge);Text(p.durationLabel+" · "+p.intensity)}}
            Text(p.purpose)
            val completed=actual.filter{it.date==p.date.toString()}
            completed.forEach{w->Text("Факт · ${w.title} · ${minutes(w.minutes)}",color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.bodySmall)}
        }}
        item{Section("Расписание","Блок",onBlock)}
        item{Panel{
            plan.forEachIndexed{i,d->
                if(i>0)HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().clickable{chosen=d.date.toString()}.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    Column(Modifier.width(34.dp),horizontalAlignment=Alignment.CenterHorizontally){SmallLabel(d.date.format(DateTimeFormatter.ofPattern("EE",ru)));Text(d.date.dayOfMonth.toString(),style=MaterialTheme.typography.titleMedium)}
                    GlyphTile(plannedSport(d),d.type=="Силовая")
                    Column(Modifier.weight(1f)){Text(d.title,style=MaterialTheme.typography.titleMedium);SmallLabel(d.durationLabel);actual.filter{it.date==d.date.toString()}.forEach{w->Text("Факт: ${w.title} · ${minutes(w.minutes)}",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.primary)}}
                    if(d.date==now)Text("Сегодня",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
                }
            }
        }}
        item{Panel{Section("Ближайший забег","Все",onRaces);if(nextRace==null)Text("Добавь цель в календарь") else {Text(nextRace.name,style=MaterialTheme.typography.titleLarge);SmallLabel("${dateLabel(nextRace.date)} · ${nextRace.distance} км · приоритет ${nextRace.priority}")}}}
        item{Source(s)}
    }
}
@Composable internal fun ActivityDashboard(s:AppState,selected:String?,onSelect:(String?)->Unit,onImport:()->Unit){
    var filter by rememberSaveable{mutableStateOf("all")}
    val w=s.workouts.find{it.id==selected}
    if(w!=null){WorkoutDetail(w);return}
    val visible=s.workouts.filter{filter=="all"||it.type==filter}
    val groups=visible.groupBy{it.date}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
        item{Text("История тренировок",style=MaterialTheme.typography.headlineLarge);SmallLabel("${s.workouts.size} активностей · импорт Garmin")}
        if(s.workouts.isEmpty())item{EmptyData(onImport)} else {
            item{Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                (listOf("all")+s.workouts.map{it.type}.distinct()).forEach{t->FilterChip(selected=filter==t,onClick={filter=t},label={Text(if(t=="all")"Все" else kind(t))})}
            }}
            groups.forEach{(date,ws)->item(key=date){SmallLabel(dateLabel(date));Spacer(Modifier.height(6.dp));Panel{ws.forEachIndexed{i,x->if(i>0)HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant);WorkoutRow(x){onSelect(x.id)}}}}}
            if(visible.isEmpty())item{Text("Нет тренировок этого типа.")}
        }
        item{Source(s)}
    }
}
@Composable private fun WorkoutDetail(w:Workout){
    val a=WorkoutAnalyzer.analyze(w)
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        item{SmallLabel("${dateLabel(w.date)} · ${kind(w.type)}");Text(w.title,style=MaterialTheme.typography.headlineLarge)}
        item{Panel{
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value(if(w.type=="run")"Дистанция" else "Длительность",if(w.type=="run")w.distanceKm?.let{num(it,2)+" км"}?:"—" else minutes(w.minutes),Modifier.weight(1f));Value(if(w.type=="run")"Длительность" else "Пульс средний",if(w.type=="run")minutes(w.minutes) else w.avgHr?.toString()?:"—",Modifier.weight(1f))}
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("Темп",w.avgPace?:"—",Modifier.weight(1f));Value("Пульс ср. / макс.","${w.avgHr?:"—"} / ${w.maxHr?:"—"}",Modifier.weight(1f))}
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("Training Effect",w.trainingEffect?.let{num(it)}?:"—",Modifier.weight(1f));Value("Нагрузка",w.trainingLoad?.let{num(it)}?:"—",Modifier.weight(1f))}
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("HR drift",w.hrDriftPct?.let{num(it)+"%"}?:"—",Modifier.weight(1f));Value("RPE",w.rpe?.toString()?:"—",Modifier.weight(1f))}
            SmallLabel("Каденс: ${w.cadenceSpm?:"—"} · ${w.device.ifBlank{"Garmin"}}")
        }}
        item{Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.primaryContainer,contentColor=MaterialTheme.colorScheme.onPrimaryContainer){Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Оценка тренировки",style=MaterialTheme.typography.labelMedium);Text(a.verdict,style=MaterialTheme.typography.titleLarge);a.next.forEach{Text(it)}}}}
        item{Panel{Text("Что получилось",style=MaterialTheme.typography.titleLarge);a.good.forEach{Text("• $it")};HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant);Text("Что улучшить",style=MaterialTheme.typography.titleLarge);a.fix.forEach{Text("• $it")}}}
        item{Panel{Text("Восстановление на следующий день",style=MaterialTheme.typography.titleLarge);Text(a.reaction);SmallLabel("Сравнение с днём тренировки, не доказательство причинной связи.")}}
        w.detailNote?.let{note->item{Panel{Text("Источник метрик",style=MaterialTheme.typography.titleMedium);Text(note)}}}
        item{SmallLabel("Insights derived in part from Garmin device-sourced data.")}
    }
}
@Composable private fun Bars(labels:List<String>,values:List<Double?>,color:Color,unit:String){
    val max=(values.filterNotNull().maxOrNull()?:0.0).coerceAtLeast(1.0)
    Row(Modifier.fillMaxWidth().height(132.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Bottom){
        values.forEachIndexed{i,v->Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
            Text(v?.let{num(it)}?:"—",style=MaterialTheme.typography.labelSmall,maxLines=1)
            Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.BottomCenter){
                if(v!=null)Box(Modifier.fillMaxWidth(.65f).fillMaxHeight((v/max).toFloat().coerceIn(.025f,1f)).background(color,RoundedCornerShape(topStart=5.dp,topEnd=5.dp)))
            }
            SmallLabel(labels[i])
        }}
    }
    SmallLabel(unit)
}
@Composable private fun LineHistory(days:List<HealthDay>,values:List<Double?>,color:Color,unit:String){
    val points=values.filterNotNull();val low=points.minOrNull()?:0.0;val high=points.maxOrNull()?:1.0;val span=(high-low).coerceAtLeast(1.0)
    if(points.isEmpty()){Text("Нет данных");return}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){SmallLabel(num(high)+" "+unit);SmallLabel("Мин. "+num(low))}
    val grid=MaterialTheme.colorScheme.outlineVariant
    Canvas(Modifier.fillMaxWidth().height(108.dp)){
        val margin=4.dp.toPx();val h=size.height-2*margin;val width=size.width-2*margin
        for(i in 0..2){val y=margin+h*i/2f;drawLine(grid,Offset(margin,y),Offset(size.width-margin,y),1.dp.toPx())}
        fun pt(i:Int,v:Double)=Offset(margin+width*i/(values.size-1).coerceAtLeast(1),margin+h*(1-(v-low)/span).toFloat())
        values.forEachIndexed{i,v->if(v!=null){val p=pt(i,v);if(i>0&&values[i-1]!=null)drawLine(color,pt(i-1,values[i-1]!!),p,2.5.dp.toPx(),StrokeCap.Round);drawCircle(color,2.dp.toPx(),p)}}
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){SmallLabel(dateLabel(days.first().date));SmallLabel(dateLabel(days.last().date))}
}
@Composable internal fun ProgressDashboard(s:AppState,onImport:()->Unit){
    var range by rememberSaveable{mutableIntStateOf(28)}
    val last=s.daily.lastOrNull()?.date?.let{LocalDate.parse(it)}
    val first=last?.minusDays((range-1).toLong())
    val days=if(first==null||last==null)emptyList() else (0 until range).mapNotNull{i->val d=first.plusDays(i.toLong()).toString();s.daily.find{it.date==d}?:HealthDay(d,null,null,null,null,null,null,null,null,null,false)}
    val ws=if(first==null)emptyList() else s.workouts.filter{it.date>=first.toString()&&it.date<=last.toString()}
    val weeks=if(first==null||last==null)emptyList() else generateSequence(weekStart(first)){it.plusWeeks(1)}.takeWhile{it<=last}.toList()
    val primary=MaterialTheme.colorScheme.primary;val loadColor=MaterialTheme.colorScheme.tertiary
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        item{Text("Динамика формы",style=MaterialTheme.typography.headlineLarge);SmallLabel("Фактические данные, без выдуманных значений")}
        if(last==null)item{EmptyData(onImport)} else {
            item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(7,14,28).forEach{n->FilterChip(selected=range==n,onClick={range=n},label={Text("$n дней")})}}}
            item{Panel{SmallLabel("${dateLabel(first!!)} — ${dateLabel(last)}");Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Value("Бег",num(ws.runKm(),2)+" км",Modifier.weight(1f));Value("Тренировки",ws.size.toString(),Modifier.weight(1f),minutes(ws.sumOf{it.minutes}))}}}
            item{Panel{Text("Беговой объём",style=MaterialTheme.typography.titleLarge);Bars(weeks.map{dateLabel(it)},weeks.map{d->ws.filter{it.date>=d.toString()&&it.date<=d.plusDays(6).toString()}.runKm()},primary,"км · недели Пн–Вс, крайние недели могут быть неполными")}}
            item{Panel{Text("Тренировочная нагрузка",style=MaterialTheme.typography.titleLarge);Bars(weeks.map{dateLabel(it)},weeks.map{d->val v=ws.filter{it.date>=d.toString()&&it.date<=d.plusDays(6).toString()}.mapNotNull{it.trainingLoad};if(v.isEmpty())null else v.sum()},loadColor,"Сумма доступных Garmin Training Load, не acute load");SmallLabel("Метрика доступна у ${ws.count{it.trainingLoad!=null}} из ${ws.size} тренировок.")}}
            item{Panel{Text("HRV",style=MaterialTheme.typography.titleLarge);LineHistory(days,days.map{it.hrv?.toDouble()},primary,"мс")}}
            item{Panel{Text("Пульс покоя",style=MaterialTheme.typography.titleLarge);LineHistory(days,days.map{it.restingHr?.toDouble()},loadColor,"уд/мин")}}
            item{Panel{Text("Продолжительность сна",style=MaterialTheme.typography.titleLarge);LineHistory(days,days.map{it.sleepSeconds?.div(3600.0)},primary,"ч")}}
            item{Panel{Text("Body Battery · максимум",style=MaterialTheme.typography.titleLarge);LineHistory(days,days.map{it.bodyBatteryHigh?.toDouble()},primary,"/100")}}
            item{Source(s)}
        }
    }
}
@Composable internal fun SettingsDashboard(s:AppState,onData:()->Unit,onBlock:()->Unit,onRaces:()->Unit){
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
        item{Text("Настройки",style=MaterialTheme.typography.headlineLarge)}
        item{Panel{
            SettingRow("download","Данные Garmin",s.snapshotDate?.let{"Снимок до ${dateLabel(it)}"}?:"Импортировать JSON",onData)
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
            SettingRow("calendar","Тренировочный блок","Объём, длительный, минимальная длительность",onBlock)
            HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
            SettingRow("flag","Календарь забегов","${s.races.size} событий",onRaces)
        }}
        item{Panel{Text("О приложении",style=MaterialTheme.typography.titleLarge);Text("Trainwise · 0.17.0");SmallLabel("Clean Athletic · тема следует системным настройкам Android. Garmin работает через офлайн-импорт.")}}
    }
}
@Composable private fun SettingRow(glyph:String,title:String,subtitle:String,action:()->Unit){
    Row(Modifier.fillMaxWidth().clickable(onClick=action).padding(vertical=10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
        GlyphTile(glyph);Column(Modifier.weight(1f)){Text(title,style=MaterialTheme.typography.titleMedium);SmallLabel(subtitle)};SportIcon("chevron",MaterialTheme.colorScheme.onSurfaceVariant,Modifier.size(18.dp))
    }
}
