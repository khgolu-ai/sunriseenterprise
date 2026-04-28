package com.sunrise.enterprise.ui.finance

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sunrise.enterprise.R
import com.sunrise.enterprise.data.api.RetrofitClient
import com.sunrise.enterprise.data.models.TransactionCreate
import kotlinx.coroutines.launch

class AddTransactionSheet : BottomSheetDialogFragment() {

    private var selectedCategory = ""
    var onTransactionAdded: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.sheet_add_transaction, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etAmount      = view.findViewById<EditText>(R.id.etAmount)
        val etItem        = view.findViewById<EditText>(R.id.etItem)
        val etEmployer    = view.findViewById<EditText>(R.id.etEmployerName)
        val etSiteId      = view.findViewById<EditText>(R.id.etSiteId)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val btnSubmit     = view.findViewById<Button>(R.id.btnSubmit)

        fun showFields(category: String) {
            selectedCategory = category
            etAmount.isVisible      = true
            etSiteId.isVisible      = true
            etDescription.isVisible = true
            btnSubmit.isVisible     = true
            etItem.isVisible        = category == "Material"
            etEmployer.isVisible    = category == "Labour"
        }

        view.findViewById<Button>(R.id.btnMaterial).setOnClickListener { showFields("Material") }
        view.findViewById<Button>(R.id.btnLabour).setOnClickListener   { showFields("Labour")   }
        view.findViewById<Button>(R.id.btnOther).setOnClickListener    { showFields("Other")    }

        btnSubmit.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull()
            val siteId = etSiteId.text.toString().trim()

            if (amount == null || siteId.isBlank() || selectedCategory.isBlank()) {
                Toast.makeText(context, "Fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false
            btnSubmit.text = "Saving..."

            val body = TransactionCreate(
                amount      = amount,
                type        = "OUT",
                category    = selectedCategory,
                site_id     = siteId,
                item        = if (selectedCategory == "Material") etItem.text.toString().trim() else null,
                description = etDescription.text.toString().ifBlank { null }
            )

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.createTransaction(body)
                    if (response.isSuccessful) {
                        Toast.makeText(context, "✅ Saved! Pending admin approval.", Toast.LENGTH_SHORT).show()
                        onTransactionAdded?.invoke()
                        dismiss()
                    } else {
                        Toast.makeText(context, "Error ${response.code()}", Toast.LENGTH_SHORT).show()
                        btnSubmit.isEnabled = true
                        btnSubmit.text = "Save Entry"
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Network error — is server running?", Toast.LENGTH_LONG).show()
                    btnSubmit.isEnabled = true
                    btnSubmit.text = "Save Entry"
                }
            }
        }
    }
}