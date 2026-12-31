package com.saleserp.android.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.saleserp.android.data.local.*
import com.saleserp.android.sync.LanSyncWorker
import kotlinx.coroutines.launch

@Composable
fun PosOfflineScreen(db: AppDatabase) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gson = remember { Gson() }

    var customerName by remember { mutableStateOf("") }
    var itemName by remember { mutableStateOf("جبنة دمياطي جردل 10 كجم") }
    var qtyText by remember { mutableStateOf("2") }
    var priceText by remember { mutableStateOf("850") }
    var paidText by remember { mutableStateOf("1700") }
    var notice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "فاتورة بيع جديدة (قاعدة الهاتف المحلية)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("اسم العميل") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = itemName,
            onValueChange = { itemName = it },
            label = { Text("الصنف") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it },
                label = { Text("الكمية") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("السعر") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = paidText,
                onValueChange = { paidText = it },
                label = { Text("المدفوع") },
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = {
                val qty = qtyText.toDoubleOrNull() ?: 1.0
                val price = priceText.toDoubleOrNull() ?: 0.0
                val total = qty * price
                val paid = paidText.toDoubleOrNull() ?: total
                val cleanCustomer = customerName.ifBlank { "عميل نقدي" }
                val now = java.time.Instant.now().toString()
                val invNumber = "AND-${System.currentTimeMillis() % 100000}"

                scope.launch {
                    val itemsJson = gson.toJson(listOf(mapOf(
                        "productId" to 1,
                        "productName" to itemName,
                        "sku" to "JR-001",
                        "quantity" to qty,
                        "unitPrice" to price,
                        "total" to total
                    )))

                    val entity = LocalInvoiceEntity(
                        invoiceNumber = invNumber,
                        invoiceDate = java.time.LocalDate.now().toString(),
                        customerName = cleanCustomer,
                        itemsJson = itemsJson,
                        totalAmount = total,
                        paidAmount = paid,
                        createdAtUtc = now
                    )
                    val localId = db.invoiceDao().insert(entity)

                    val exportPayload = mapOf(
                        "id" to localId,
                        "invoiceNumber" to invNumber,
                        "date" to entity.invoiceDate,
                        "customerId" to 1,
                        "customerName" to cleanCustomer,
                        "items" to listOf(mapOf(
                            "productId" to 1,
                            "productName" to itemName,
                            "sku" to "JR-001",
                            "quantity" to qty,
                            "unitPrice" to price,
                            "total" to total
                        )),
                        "subtotal" to total,
                        "discount" to 0,
                        "tax" to 0,
                        "total" to total,
                        "paymentMethod" to if (paid >= total) "نقدي" else "آجل",
                        "paidAmount" to paid,
                        "invoiceType" to "sale",
                        "status" to if (paid >= total) "مدفوعة" else "معلقة",
                        "notes" to "مسجلة من تطبيق الأندرويد"
                    )

                    db.syncOutboxDao().enqueue(
                        PendingSyncEntity(
                            entityType = "invoice",
                            entityLocalId = localId,
                            label = invNumber,
                            payloadJson = gson.toJson(exportPayload),
                            createdAtUtc = now
                        )
                    )
                    LanSyncWorker.triggerImmediate(context)
                    notice = "تم حفظ الفاتورة $invNumber محلياً في قاعدة الهاتف ووضعها في طابور المزامنة للماستر."
                    customerName = ""
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("حفظ الفاتورة في قاعدة الهاتف المحلية")
        }

        if (notice != null) {
            Text(text = notice!!, color = MaterialTheme.colorScheme.primary)
        }
    }
}