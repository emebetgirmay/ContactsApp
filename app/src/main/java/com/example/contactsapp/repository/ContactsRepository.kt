package com.example.contactsapp.repository

import androidx.lifecycle.LiveData
import com.example.contactsapp.ContactsApp
import com.example.contactsapp.database.ContactsDatabase
import com.example.contactsapp.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class ContactsRepository {
        val database = ContactsDatabase.getDatabase(
            ContactsApp.appContext)
        suspend fun saveContact(contact: Contact) {
            withContext(Dispatchers.IO) {
                database.contactDao().insertContact(contact)
            }
        }
        fun getContacts(): LiveData<List<Contact>> {
            return database.contactDao().getAllContacts()
        }
        fun getContactById(contactId: Int): LiveData<Contact> {
            return database.contactDao().getContactById(contactId)
        }
    }
