package com.example.convert

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var categorySpinner: Spinner
    private lateinit var inputValue: EditText
    private lateinit var fromUnitSpinner: Spinner
    private lateinit var toUnitSpinner: Spinner
    private lateinit var convertButton: Button
    private lateinit var resultValue: TextView

    private lateinit var units: MutableMap<String, MutableMap<String, Double>>
    private lateinit var categories: ArrayList<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        categorySpinner = findViewById(R.id.categorySpinner)
        inputValue = findViewById(R.id.inputValue)
        fromUnitSpinner = findViewById(R.id.fromUnitSpinner)
        toUnitSpinner = findViewById(R.id.toUnitSpinner)
        convertButton = findViewById(R.id.convertButton)
        resultValue = findViewById(R.id.resultValue)

        initializeUnits()

        categories = ArrayList(units.keys)
        if (categories.isEmpty()) {
            resultValue.text = "Tidak ada kategori unit yang tersedia."
            categorySpinner.isEnabled = false
            inputValue.isEnabled = false
            fromUnitSpinner.isEnabled = false
            toUnitSpinner.isEnabled = false
            convertButton.isEnabled = false
            return
        }

        val categoryAdapter: ArrayAdapter<String> = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter

        val itemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (parent?.id == R.id.categorySpinner) {
                    populateUnitSpinners()
                }
                convertUnits()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        categorySpinner.onItemSelectedListener = itemSelectedListener
        fromUnitSpinner.onItemSelectedListener = itemSelectedListener
        toUnitSpinner.onItemSelectedListener = itemSelectedListener

        inputValue.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                convertUnits()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        convertButton.setOnClickListener {
            convertUnits()
        }

        if (categories.isNotEmpty()) {

        }
    }

    private fun initializeUnits() {
        units = mutableMapOf()
        // "Meter" to 1.0 (1 Meter = 1 Meter)
        // "Kilometer" to 1000.0 (1 Kilometer = 1000 Meter)
        // "Sentimeter" to 0.01 (1 Sentimeter = 0.01 Meter)
        // "Mil" to 1609.34 (1 Mil = 1609.34 Meter)
        // "Kaki" to 0.3048 (1 Kaki = 0.3048 Meter)
        val lengthUnits = mutableMapOf("Meter" to 1.0, "Kilometer" to 1000.0, "Sentimeter" to 0.01, "Mil" to 1609.34, "Kaki" to 0.3048)
        units["Panjang"] = lengthUnits


        // "Kilogram" to 1.0 (1 Kilogram = 1 Kilogram)
        // "Gram" to 0.001 (1 Gram = 0.001 Kilogram)
        // "Pound" to 0.453592 (1 Pound = 0.453592 Kilogram)
        // "Ons" to 0.0283495 (1 Ons = 0.0283495 Kilogram)
        val weightUnits = mutableMapOf("Kilogram" to 1.0, "Gram" to 0.001, "Pound" to 0.453592, "Ons" to 0.0283495)
        units["Berat"] = weightUnits


        val temperatureUnits = mutableMapOf("Celsius" to 0.0, "Fahrenheit" to 0.0, "Kelvin" to 0.0)
        units["Suhu"] = temperatureUnits
    }

    private fun populateUnitSpinners() {
        val selectedCategory = categorySpinner.selectedItem?.toString() // Tambahkan ? untuk null safety
        if (selectedCategory == null) {
            fromUnitSpinner.adapter = null
            toUnitSpinner.adapter = null
            if (::resultValue.isInitialized) { // Pastikan resultValue sudah diinisialisasi
                resultValue.text = getString(R.string.select_category_first)
            }
            return
        }

        val currentUnitsMap = units[selectedCategory]

        if (currentUnitsMap != null && currentUnitsMap.isNotEmpty()) {
            val unitNames = ArrayList(currentUnitsMap.keys)
            val unitAdapter: ArrayAdapter<String> = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                unitNames
            )
            unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            val fromSelectedPosition = fromUnitSpinner.selectedItemPosition
            val toSelectedPosition = toUnitSpinner.selectedItemPosition

            fromUnitSpinner.adapter = unitAdapter
            toUnitSpinner.adapter = unitAdapter

            if (fromSelectedPosition != AdapterView.INVALID_POSITION && fromSelectedPosition < unitNames.size) {
                fromUnitSpinner.setSelection(fromSelectedPosition)
            } else {
                fromUnitSpinner.setSelection(0)
            }

            if (toSelectedPosition != AdapterView.INVALID_POSITION && toSelectedPosition < unitNames.size) {
                toUnitSpinner.setSelection(toSelectedPosition)
            } else {
                if (unitNames.size > 1) {
                    toUnitSpinner.setSelection(1)
                } else {
                    toUnitSpinner.setSelection(0)
                }
            }
        } else {
            fromUnitSpinner.adapter = null
            toUnitSpinner.adapter = null
            if (::resultValue.isInitialized) {
                resultValue.text = getString(R.string.no_units_for_category)
            }
        }

    }

    private fun convertUnits() {
        if (!::inputValue.isInitialized || !::categorySpinner.isInitialized ||
            !::fromUnitSpinner.isInitialized || !::toUnitSpinner.isInitialized ||
            !::resultValue.isInitialized) {
            return
        }

        val inputValueStr = inputValue.text.toString()

        if (inputValueStr.isEmpty()) {
            resultValue.text = "--"
            resultValue.setTextColor(ContextCompat.getColor(this, R.color.default_text_color))
            return
        }

        val valueToConvert: Double
        try {
            valueToConvert = inputValueStr.toDouble()
        } catch (e: NumberFormatException) {
            resultValue.text = getString(R.string.invalid_input)
            resultValue.setTextColor(ContextCompat.getColor(this, R.color.error_text_color))
            return
        }

        val selectedCategory = categorySpinner.selectedItem?.toString()
        val fromUnitName = fromUnitSpinner.selectedItem?.toString()
        val toUnitName = toUnitSpinner.selectedItem?.toString()

        if (selectedCategory == null || fromUnitName == null || toUnitName == null) {
            resultValue.text = getString(R.string.select_units_prompt)
            resultValue.setTextColor(ContextCompat.getColor(this, R.color.default_text_color))
            return
        }

        var result: Double = valueToConvert

        val conversionFactors = units[selectedCategory]
        if (conversionFactors != null) {
            val factorFrom = conversionFactors[fromUnitName]
            val factorTo = conversionFactors[toUnitName]

            if (factorFrom != null && factorTo != null) {
                if (selectedCategory == "Suhu") {
                    result = when (fromUnitName) {
                        "Celsius" -> when (toUnitName) {
                            "Fahrenheit" -> (valueToConvert * 9.0 / 5.0) + 32.0
                            "Kelvin" -> valueToConvert + 273.15
                            else -> valueToConvert
                        }
                        "Fahrenheit" -> when (toUnitName) {
                            "Celsius" -> (valueToConvert - 32.0) * 5.0 / 9.0
                            "Kelvin" -> ((valueToConvert - 32.0) * 5.0 / 9.0) + 273.15
                            else -> valueToConvert
                        }
                        "Kelvin" -> when (toUnitName) {
                            "Celsius" -> valueToConvert - 273.15
                            "Fahrenheit" -> ((valueToConvert - 273.15) * 9.0 / 5.0) + 32.0
                            else -> valueToConvert
                        }
                        else -> valueToConvert
                    }
                } else {

                    val valueInBaseUnit = valueToConvert * factorFrom


                    if (factorTo == 0.0) { // Hindari pembagian dengan nol
                        resultValue.text = "Faktor konversi tujuan tidak boleh nol."
                        resultValue.setTextColor(ContextCompat.getColor(this, R.color.error_text_color))
                        return
                    }
                    result = valueInBaseUnit / factorTo
                }
            } else {
                resultValue.text = getString(R.string.conversion_factor_missing)
                resultValue.setTextColor(ContextCompat.getColor(this, R.color.error_text_color))
                return
            }
        } else {
            resultValue.text = getString(R.string.category_data_missing)
            resultValue.setTextColor(ContextCompat.getColor(this, R.color.error_text_color))
            return
        }

        resultValue.text = String.format("%.4f %s", result, toUnitName)
        resultValue.setTextColor(ContextCompat.getColor(this, R.color.default_text_color))
    }
}
