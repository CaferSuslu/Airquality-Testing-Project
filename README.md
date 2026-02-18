# Airquality-Testing-Project
AirQuality loads air quality rows into a states hash table. Each State stores counties in its own chained hash table that rehashes when load factor is hit. For each row it adds the county, then adds or updates a pollutant’s AQI/color. It can compute per state avg AQI plus highest/lowest counties, and list counties over a pollutant threshold.
