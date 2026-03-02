package com.example.module_43

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

fun loadRepos(context: Context): List<Repo> {
    val jsonString = context.assets
        .open("github_repos.json")
        .bufferedReader()
        .use { it.readText() }

    return Json.decodeFromString(jsonString)
}