package com.example.farmconnect.models

data class ProblemModel(
    var id: String = "",
    var farmerId: String = "",
    var farmerName: String = "",
    var farmerPhone: String = "",
    var title: String = "",
    var description: String = "",
    var animalType: String = "",
    var imageUrl: String = "",
    var status: String = "open",
    var timestamp: Long = 0L,
    var assignedVetName: String = "",
    var assignedVetId: String = "",
    var requestedByVetName: String = "",
    var requestedByVetId: String = ""
)