NAMESPACE ?= jp/kyocera
BUILD_TMP = $(CURDIR)/tmp
FRAMEWORK ?= $(BUILD_TMP)/framework.jar
STUB_SRC = $(CURDIR)/kcfp-stub/src/main/java

.PHONY: all build clean

all: build

stub-maker/build/libs/stub-maker-1.0.0.jar:
	cd stub-maker && gradle jar

$(FRAMEWORK):
	mkdir -p $(dir $@)
	adb pull /system/framework/framework.jar $@

$(BUILD_TMP)/classes.jar: $(FRAMEWORK)
	mkdir -p $(BUILD_TMP)
	-d2j-dex2jar $(FRAMEWORK) -o $@ --force || true
	test -f $@ || (echo "Error: dex2jar failed to produce output" && exit 1)

$(BUILD_TMP)/namespace: $(BUILD_TMP)/classes.jar
	rm -rf $@
	mkdir -p $@
	unzip -q $< "$(NAMESPACE)/*" -d $@ || true
	test -d $@ && [ "$$(find $@ -name '*.class' | wc -l)" -gt 0 ] || (echo "Error: No classes found for $(NAMESPACE)" && exit 1)

$(BUILD_TMP)/stubs: $(BUILD_TMP)/namespace stub-maker/build/libs/stub-maker-1.0.0.jar
	rm -rf $@
	mkdir -p $@
	java -jar stub-maker/build/libs/stub-maker-1.0.0.jar $(BUILD_TMP)/namespace $@

$(STUB_SRC): $(BUILD_TMP)/stubs
	rm -rf $@
	mkdir -p $@
	jadx -q -d $@ $<
	mv $@/sources/* $@/
	rmdir $@/sources

build: $(STUB_SRC)

clean:
	@echo "Cleaning up..."
	@rm -rf $(BUILD_TMP) $(STUB_SRC)
	@cd stub-maker && gradle clean -q
