package com.saleserp.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object SyncState {
    const val PENDING = "PENDING"
    const val SYNCED = "SYNCED"
    const val FAILED = "FAILED"
}

@Entity(tableName = "parties")
data class LocalPartyEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val remoteCode: String = "",
    val partyType: String = "customer",
    val name: String,
    val phone: String = "",
    val city: String = "",
    val address: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val balance: Double = 0.0,
    val syncStatus: String = SyncState.PENDING,
    val updatedAtUtc: String
)

@Entity(tableName = "items")
data class LocalItemEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val sku: String,
    val itemName: String,
    val unit: String = "جردل",
    val salePrice: Double,
    val supplierPrice: Double = 0.0,
    val stock: Double = 0.0,
    val cheeseColor: String = "بيضاء",
    val syncStatus: String = SyncState.PENDING,
    val updatedAtUtc: String
)

@Entity(tableName = "invoices")
data class LocalInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val invoiceNumber: String,
    val invoiceDate: String,
    val invoiceType: String = "sale",
    val customerName: String,
    val itemsJson: String,
    val discount: Double = 0.0,
    val totalAmount: Double,
    val paidAmount: Double,
    val paymentMethod: String = "نقدي",
    val deliveryAddress: String = "",
    val deliveryLat: Double? = null,
    val deliveryLng: Double? = null,
    val notes: String = "",
    val syncStatus: String = SyncState.PENDING,
    val createdAtUtc: String
)

@Entity(tableName = "sync_outbox")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true) val queueId: Long = 0,
    val entityType: String, // "customer" | "product" | "invoice"
    val entityLocalId: Long,
    val label: String,
    val payloadJson: String,
    val syncStatus: String = SyncState.PENDING,
    val attempts: Int = 0,
    val errorMessage: String? = null,
    val createdAtUtc: String,
    val syncedAtUtc: String? = null
)