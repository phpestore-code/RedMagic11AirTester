package com.arrestmenu.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch

private val Bg = Color(0xFF08090D)
private val Card = Color(0xFF15171D)
private val Stroke = Color(0xFF484B53)
private val Green = Color(0xFF36D47D)
private val Gold = Color(0xFFFFCA45)
private val Muted = Color(0xFFB7BAC2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,9,13)
        window.navigationBarColor = android.graphics.Color.rgb(8,9,13)
        setContent { MaterialTheme(colorScheme = darkColorScheme(background=Bg, surface=Card, primary=Green)) { MenuScreen() } }
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().border(1.dp, Stroke, RoundedCornerShape(24.dp)).background(Card.copy(alpha=.94f), RoundedCornerShape(24.dp)).padding(16.dp), content=content)
}
@Composable
private fun Label(text:String, size:Int=14, color:Color=Color.White, bold:Boolean=false, modifier:Modifier=Modifier) {
    Text(text, modifier=modifier, color=color, fontSize=size.sp, fontWeight=if(bold) FontWeight.Bold else FontWeight.Normal, lineHeight=(size+5).sp)
}
@Composable
private fun MenuScreen() {
    var section by remember { mutableStateOf("Главная") }
    var query by remember { mutableStateOf("") }
    val sections = listOf("Подработка" to "hh.", "АвтоТорг" to "🔵", "Маркетплейс" to "🛍", "Телега" to "➤",
        "Автосалон" to "🚘", "СТО" to "🔧", "ТаксоGO" to "Go", "Аукцион Live" to "🔨",
        "Недвижимость" to "🏠", "Автоклубы" to "★", "VIP" to "👑", "Настройки" to "⚙",
        "Бизнес" to "▦", "Азарт" to "🎲", "Улица" to "⚔", "Сервисы" to "▤")
    val nav = listOf("Главная","Портфель","Гараж","Профиль")
    Column(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=16.dp, vertical=12.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Label("СБЕРЕГАЙ · ОСНОВНОЙ СЧЁТ",15,Muted,true)
                    Label(if(section=="Главная") "Счёт арестован" else section,32,Color.White,true)
                    Label("ФССП: счёт арестован",16,Color(0xFFFF7777),true)
                }
                IconButton(onClick={section="Настройки"}) { Icon(Icons.Default.Settings,null,tint=Color.White) }
            }
            Panel {
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Label("НАЛИЧНЫЕ",13,Muted,true); Label("Арест: половина дохода — приставам",12,Muted) }
                    Label("1 272 000 ₽",23,Gold,true)
                }
            }
            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Panel(Modifier.weight(1f)) {
                    Label("◉  41",30,Green,true); Label("Уровень · ID 82068343",12,Muted); Label("3 774 / 5 884 XP",15,Color.White,true)
                }
                Panel(Modifier.weight(1f)) {
                    Label("🔨  Аукцион",16,Gold,true); Label("5 лотов",25,Color.White,true); Label("Новый через 1:20",12,Muted); Label("День 3553",12,Muted)
                }
            }
            if(section=="Главная") {
                LazyVerticalGrid(columns=GridCells.Fixed(4), modifier=Modifier.height(390.dp), userScrollEnabled=false, horizontalArrangement=Arrangement.spacedBy(8.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    items(sections) { (name,icon) ->
                        Column(Modifier.fillMaxWidth().clickable { section=name }.padding(vertical=4.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                            Box(Modifier.size(66.dp).background(Brush.linearGradient(listOf(Color(0xFF323846),Color(0xFF111319))),RoundedCornerShape(18.dp)).border(1.dp,Stroke,RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center) { Label(icon,27,Gold,true) }
                            Spacer(Modifier.height(5.dp)); Label(name,11,Color.White,true,Modifier.fillMaxWidth(),)
                        }
                    }
                }
                OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),placeholder={Text("Поиск разделов")},singleLine=true)
                if(query.isNotBlank()) sections.filter{it.first.contains(query,true)}.forEach{Text(it.first,Modifier.fillMaxWidth().clickable{section=it.first}.padding(8.dp),color=Color.White)}
            } else {
                Panel {
                    Label(section.uppercase(),20,Gold,true)
                    Spacer(Modifier.height(8.dp))
                    Label("Раздел открыт",18,Color.White,true)
                    Label("Здесь будут задания, события и функции раздела.",14,Muted)
                    listOf("Обзор","Активные задания","История","Награды").forEach { item ->
                        TextButton(onClick={}) { Text(item,color=Color.White) }
                    }
                    Button(onClick={section="Главная"},colors=ButtonDefaults.buttonColors(containerColor=Green)) { Text("На главную",color=Bg) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color(0xFF111319)).navigationBarsPadding().padding(horizontal=8.dp, vertical=8.dp), horizontalArrangement=Arrangement.SpaceEvenly) {
            nav.forEach { item ->
                TextButton(onClick={section=item}) { Text(item,color=if(section==item) Green else Muted,fontWeight=FontWeight.Bold) }
            }
        }
    }
}