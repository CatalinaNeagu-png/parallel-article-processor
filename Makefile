MAIN_CLASS = tema1.Tema1
BIN_DIR = ../bin
LIB_DIR = ./lib

JACKSON_JARS = $(LIB_DIR)/jackson-core-2.20.1.jar:$(LIB_DIR)/jackson-databind-2.20.1.jar:$(LIB_DIR)/jackson-annotations-2.20-rc1.jar

.PHONY: build run clean

build:
	javac -cp "$(JACKSON_JARS)" -d $(BIN_DIR) tema1/*.java

run: build
	java -cp "$(BIN_DIR):$(JACKSON_JARS)" $(MAIN_CLASS) $(ARGS)

clean:
	rm -rf $(BIN_DIR)