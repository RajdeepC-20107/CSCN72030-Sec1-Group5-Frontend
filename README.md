# CSCN72030-Sec1-Group5-Frontend

This is the remote control application for the [theatre control hub](https://github.com/RajdeepC-20107/CSCN72030-Sec1-Group5)

## Hub connection

The default API URL is `http://10.0.2.2:5207/`, which is suitable for an Android emulator connecting to a Hub running on the host machine. 
To use another Hub address, update the `gradle.properties` file:

```properties
API_BASE_URL=http://YOU-HUB-HOST:PORT/
```