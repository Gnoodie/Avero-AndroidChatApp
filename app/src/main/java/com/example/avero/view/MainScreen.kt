package com.example.avero.view

import android.graphics.drawable.Icon
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.avero.NavItem

@Composable
fun MainScreen(modifier: Modifier=Modifier){
    val navItemList= listOf(
        NavItem("Home", Icons.Default.Home,0),
        NavItem("Danh ba",Icons.Default.AccountBox,5),
        NavItem("Cai dat",Icons.Default.Settings,0)
    )
    var selectedIndex by remember {
        mutableStateOf(0)
    }

    Scaffold(
        modifier=modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                navItemList.forEachIndexed{index, navItem ->
                    NavigationBarItem(
                        selected = selectedIndex==index,
                        onClick = {
                            selectedIndex=index
                        },
                        icon = {
                            BadgedBox(badge = {
                                if(navItem.badgeCount>0){
                                    Badge(){
                                        Text(text = navItem.badgeCount.toString())
                                    }
                                }
                            })
                            {
                                Icon(imageVector=navItem.icon, contentDescription = "Icon")
                            }
                             },
                        label ={Text(navItem.label)}
                    )
                }
            }
        }
        ) { innerPadding->
        ContentScreen(modifier=Modifier.padding(innerPadding),selectedIndex=selectedIndex)
    }
}

@Composable
fun ContentScreen(modifier: Modifier,selectedIndex: Int){
    when(selectedIndex){
        0-> HomeScreen();
        1-> ContactScreen();
        2-> SettingScreen()
    }
}