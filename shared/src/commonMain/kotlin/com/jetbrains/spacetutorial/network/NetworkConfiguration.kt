package com.jetbrains.spacetutorial.network

import com.jetbrains.spacetutorial.data.service.ServiceConstants

class NetworkConfiguration (
    val apiKey: String = PERSONAL_KEY,
    val baseUrl: String = ServiceConstants.HOST

)

private const val PERSONAL_KEY = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI2MGZhYzE0YjBjM2VlYTFmYzIxMTJmZTE2MmJmZTU2YyIsIm5iZiI6MTcyMDM0NTcyMy40MTY5OTk4LCJzdWIiOiI2NjhhNjQ3YjM2MTQ1NDc3Mjk2MTdiZWQiLCJzY29wZXMiOlsiYXBpX3JlYWQiXSwidmVyc2lvbiI6MX0.79k-btJ2WgwVFTCCA96Gnbyk3SdZn62DKlBJIFvQ2LU"