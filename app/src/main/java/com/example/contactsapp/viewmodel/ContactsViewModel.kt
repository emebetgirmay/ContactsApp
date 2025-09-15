package com.example.contactsapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactsapp.model.Contact
import com.example.contactsapp.repository.ContactsRepository
import kotlinx.coroutines.launch

class ContactsViewModel: ViewModel() {
    val contacts = MutableLiveData<List<Contact>>()
    val repo = ContactsRepository()
    fun getContacts(){
        repo.getContacts().observeForever {
            contacts.value = it
        }
    }
    fun saveContact(contact: Contact){
        viewModelScope.launch {
            repo.saveContact(contact)
        }
    }
}