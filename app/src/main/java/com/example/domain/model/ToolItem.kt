package com.example.domain.model

enum class ToolCategory(val label: String) {
    CORE("Core & Math"),
    MONEY("Money & Tax"),
    FINANCE("Loans & Wealth"),
    DATE_HEALTH("Date & Health"),
    CONVERTERS("Unit & Tech Converters")
}

enum class ToolId(
    val route: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val category: ToolCategory
) {
    MAIN_CALCULATOR(
        route = "tool/calculator",
        title = "Main Calculator",
        shortTitle = "Calculator",
        subtitle = "Basic & Scientific",
        category = ToolCategory.CORE
    ),
    NOTE_CALCULATOR(
        route = "tool/note_calculator",
        title = "Note Calculator",
        shortTitle = "Note Counter",
        subtitle = "₹2 to ₹500 Notes",
        category = ToolCategory.MONEY
    ),
    PERCENTAGE(
        route = "tool/percentage",
        title = "Percentage Calculator",
        shortTitle = "Percentage",
        subtitle = "Find % Easily",
        category = ToolCategory.CORE
    ),
    DISCOUNT(
        route = "tool/discount",
        title = "Discount Calculator",
        shortTitle = "Discount",
        subtitle = "Calculate Discount",
        category = ToolCategory.MONEY
    ),
    GST(
        route = "tool/gst",
        title = "GST Calculator",
        shortTitle = "GST Calculator",
        subtitle = "GST & Tax",
        category = ToolCategory.MONEY
    ),
    PROFIT_LOSS(
        route = "tool/profit_loss",
        title = "Profit & Loss Calculator",
        shortTitle = "Profit & Loss",
        subtitle = "Find Profit/Loss",
        category = ToolCategory.MONEY
    ),
    CURRENCY(
        route = "tool/currency",
        title = "Currency Converter",
        shortTitle = "Currency",
        subtitle = "Offline Fixed Rates",
        category = ToolCategory.MONEY
    ),
    EMI(
        route = "tool/emi",
        title = "EMI Calculator",
        shortTitle = "EMI",
        subtitle = "Monthly Installment",
        category = ToolCategory.FINANCE
    ),
    LOAN(
        route = "tool/loan",
        title = "Loan Calculator",
        shortTitle = "Loan",
        subtitle = "Prepay & Total Cost",
        category = ToolCategory.FINANCE
    ),
    SIP(
        route = "tool/sip",
        title = "SIP Calculator",
        shortTitle = "SIP Calculator",
        subtitle = "Mutual Fund Returns",
        category = ToolCategory.FINANCE
    ),
    AGE(
        route = "tool/age",
        title = "Age Calculator",
        shortTitle = "Age",
        subtitle = "Exact Age & Birthday",
        category = ToolCategory.DATE_HEALTH
    ),
    DATE(
        route = "tool/date",
        title = "Date Calculator",
        shortTitle = "Date Calculator",
        subtitle = "Dates & Days",
        category = ToolCategory.DATE_HEALTH
    ),
    BMI(
        route = "tool/bmi",
        title = "BMI Calculator",
        shortTitle = "BMI",
        subtitle = "Body Mass Index",
        category = ToolCategory.DATE_HEALTH
    ),
    AREA(
        route = "tool/area",
        title = "Area Calculator",
        shortTitle = "Area",
        subtitle = "Units & Shapes",
        category = ToolCategory.CONVERTERS
    ),
    LENGTH(
        route = "tool/length",
        title = "Length Converter",
        shortTitle = "Length",
        subtitle = "mm, cm, m, km",
        category = ToolCategory.CONVERTERS
    ),
    MASS(
        route = "tool/mass",
        title = "Mass Converter",
        shortTitle = "Mass",
        subtitle = "g, kg, lb, oz",
        category = ToolCategory.CONVERTERS
    ),
    TEMPERATURE(
        route = "tool/temperature",
        title = "Temperature Converter",
        shortTitle = "Temperature",
        subtitle = "°C / °F / K",
        category = ToolCategory.CONVERTERS
    ),
    SPEED(
        route = "tool/speed",
        title = "Speed Converter",
        shortTitle = "Speed",
        subtitle = "km/h, mph, m/s",
        category = ToolCategory.CONVERTERS
    ),
    TIME(
        route = "tool/time",
        title = "Time Calculator",
        shortTitle = "Time",
        subtitle = "Add / Subtract",
        category = ToolCategory.CONVERTERS
    ),
    VOLUME(
        route = "tool/volume",
        title = "Volume Converter",
        shortTitle = "Volume",
        subtitle = "L, mL, gal, m³",
        category = ToolCategory.CONVERTERS
    ),
    DATA_STORAGE(
        route = "tool/data_storage",
        title = "Data Storage Converter",
        shortTitle = "Data Storage",
        subtitle = "KB, MB, GB, TB",
        category = ToolCategory.CONVERTERS
    ),
    NUMBER_SYSTEM(
        route = "tool/number_system",
        title = "Number System Converter",
        shortTitle = "Number Base",
        subtitle = "Bin, Oct, Dec, Hex",
        category = ToolCategory.CONVERTERS
    );

    companion object {
        val homeFeatured: List<ToolId> = listOf(
            MAIN_CALCULATOR,
            PERCENTAGE,
            DISCOUNT,
            GST,
            PROFIT_LOSS,
            CURRENCY,
            DATE,
            LENGTH,
            TEMPERATURE,
            SPEED,
            TIME,
            VOLUME
        )

        val homePopular: List<ToolId> = listOf(
            SIP,
            LOAN,
            EMI,
            BMI,
            AGE,
            AREA,
            MASS,
            DATA_STORAGE,
            NUMBER_SYSTEM
        )
    }
}
