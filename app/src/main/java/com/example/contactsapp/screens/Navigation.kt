package com.example.contactsapp.screens

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

sealed class Screen(val route: String){
    object Contacts: Screen("contacts")
    object AddContact: Screen("addContact")
}
@Composable
fun AppNavigation(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Contacts.route)
    {
        composable(Screen.Contacts.route) {
            ContactsScreen(onClickAddContact = {navController.navigate(Screen.AddContact.route)})
        }
        composable(Screen.AddContact.route) {
            AddContactScreen(onClickBack = {navController.popBackStack()})
        }
    }
}