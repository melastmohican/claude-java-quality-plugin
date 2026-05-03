#!/bin/bash
set -e

echo "Building Java Quality MCP Plugin..."
mvn clean package

echo "Build complete. Fat jar is located in target/ directory."
