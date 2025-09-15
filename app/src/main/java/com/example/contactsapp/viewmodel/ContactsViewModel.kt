package com.example.contactsapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactsapp.model.Contact
import com.example.contactsapp.repository.ContactsRepository


import kotlinx.coroutines.launch

class ContactsViewModel : ViewModel() {
    val contacts = MutableLiveData<List<Contact>>()
    val repo = ContactsRepository()
    val contactLiveData = MutableLiveData<Contact?>()

    fun getContacts() {
        repo.getContacts().observeForever { contactList ->
            contacts.value = contactList
        }
    }

    fun saveContact(contact: Contact) {
        viewModelScope.launch {
            repo.saveContact(contact)
        }
    }


    fun getContactById(contactId: Int) {
        repo.getContactById(contactId).observeForever { contact ->
            contactLiveData.value = contact
        }
    }

}