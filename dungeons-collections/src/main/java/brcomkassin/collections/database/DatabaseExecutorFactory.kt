package brcomkassin.collections.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.plugin.Plugin

object DatabaseExecutorFactory {

    fun createWithPlugin(plugin: Plugin): DatabaseExecutor {
        return createWithFileConfiguration(plugin.config)
    }

    private fun createWithFileConfiguration(fileConfiguration: FileConfiguration): DatabaseExecutor {
        val configurationSection = fileConfiguration.getConfigurationSection("database")
        if (configurationSection == null)
            throw IllegalStateException("Configuration Section `database` is null")
        return createWithConfigurationSection(configurationSection)
    }

    private fun createWithConfigurationSection(configurationSection: ConfigurationSection): DatabaseExecutor {
        return DatabaseExecutor(
            HikariDataSource(
                HikariConfig().apply {
                    jdbcUrl = configurationSection.getString("jdbcUrl")
                    username = configurationSection.getString("username")
                    password = configurationSection.getString("password")
                }
            )
        )
    }
}
