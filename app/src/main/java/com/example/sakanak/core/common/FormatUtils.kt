package com.example.sakanak.core.common

import java.util.Locale

fun formatPrice(price: Int): String = String.format(Locale.US, "%,d", price)

