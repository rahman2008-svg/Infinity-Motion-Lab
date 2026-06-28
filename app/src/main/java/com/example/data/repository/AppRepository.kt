package com.example.data.repository

import com.example.data.database.AppDao
import com.example.data.model.ExportHistoryItem
import com.example.data.model.Project
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allProjects: Flow<List<Project>> = appDao.getAllProjects()
    val allExports: Flow<List<ExportHistoryItem>> = appDao.getAllExports()

    suspend fun getProjectById(id: Int): Project? {
        return appDao.getProjectById(id)
    }

    suspend fun insertProject(project: Project): Long {
        return appDao.insertProject(project)
    }

    suspend fun updateProject(project: Project) {
        appDao.updateProject(project)
    }

    suspend fun deleteProject(project: Project) {
        appDao.deleteProject(project)
    }

    suspend fun insertExport(export: ExportHistoryItem): Long {
        return appDao.insertExport(export)
    }

    suspend fun deleteExport(export: ExportHistoryItem) {
        appDao.deleteExport(export)
    }
}
