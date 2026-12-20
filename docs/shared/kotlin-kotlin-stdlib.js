//region block: polyfills
(function () {
  (function () {
    if (typeof globalThis === 'object')
      return;
    Object.defineProperty(Object.prototype, '__magic__', {get: function () {
      return this;
    }, configurable: true});
    __magic__.globalThis = __magic__;
    delete Object.prototype.__magic__;
  }());
}());
(function () {
  if (typeof Math.imul === 'undefined') {
    Math.imul = function imul(a, b) {
      return (a & 4.29490176E9) * (b & 65535) + (a & 65535) * (b | 0) | 0;
    };
  }
}());
(function () {
  if (typeof ArrayBuffer.isView === 'undefined') {
    ArrayBuffer.isView = function (a) {
      return a != null && a.__proto__ != null && a.__proto__.__proto__ === Int8Array.prototype.__proto__;
    };
  }
}());
(function () {
  if (typeof Array.prototype.fill === 'undefined') {
    // Polyfill from https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Array/fill#Polyfill
    Object.defineProperty(Array.prototype, 'fill', {value: function (value) {
      // Steps 1-2.
      if (this == null) {
        throw new TypeError('this is null or not defined');
      }
      var O = Object(this); // Steps 3-5.
      var len = O.length >>> 0; // Steps 6-7.
      var start = arguments[1];
      var relativeStart = start >> 0; // Step 8.
      var k = relativeStart < 0 ? Math.max(len + relativeStart, 0) : Math.min(relativeStart, len); // Steps 9-10.
      var end = arguments[2];
      var relativeEnd = end === undefined ? len : end >> 0; // Step 11.
      var finalValue = relativeEnd < 0 ? Math.max(len + relativeEnd, 0) : Math.min(relativeEnd, len); // Step 12.
      while (k < finalValue) {
        O[k] = value;
        k++;
      }
      ; // Step 13.
      return O;
    }});
  }
  [Int8Array, Int16Array, Uint16Array, Int32Array, Float32Array, Float64Array].forEach(function (TypedArray) {
    if (typeof TypedArray.prototype.fill === 'undefined') {
      Object.defineProperty(TypedArray.prototype, 'fill', {value: Array.prototype.fill});
    }
  });
}());
(function () {
  if (typeof Math.clz32 === 'undefined') {
    Math.clz32 = function (log, LN2) {
      return function (x) {
        var asUint = x >>> 0;
        if (asUint === 0) {
          return 32;
        }
        return 31 - (log(asUint) / LN2 | 0) | 0; // the "| 0" acts like math.floor
      };
    }(Math.log, Math.LN2);
  }
}());
(function () {
  if (typeof String.prototype.endsWith === 'undefined') {
    Object.defineProperty(String.prototype, 'endsWith', {value: function (searchString, position) {
      var subjectString = this.toString();
      if (position === undefined || position > subjectString.length) {
        position = subjectString.length;
      }
      position -= searchString.length;
      var lastIndex = subjectString.indexOf(searchString, position);
      return lastIndex !== -1 && lastIndex === position;
    }});
  }
}());
(function () {
  if (typeof String.prototype.startsWith === 'undefined') {
    Object.defineProperty(String.prototype, 'startsWith', {value: function (searchString, position) {
      position = position || 0;
      return this.lastIndexOf(searchString, position) === position;
    }});
  }
}());
//endregion
(function (factory) {
  if (typeof define === 'function' && define.amd)
    define(['exports'], factory);
  else if (typeof exports === 'object')
    factory(module.exports);
  else
    globalThis['kotlin-kotlin-stdlib'] = factory(typeof globalThis['kotlin-kotlin-stdlib'] === 'undefined' ? {} : globalThis['kotlin-kotlin-stdlib']);
}(function (_) {
  'use strict';
  //region block: imports
  var imul = Math.imul;
  var isView = ArrayBuffer.isView;
  var clz32 = Math.clz32;
  //endregion
  //region block: pre-declaration
  initMetadataForInterface(CharSequence, 'CharSequence');
  initMetadataForInterface(Comparable, 'Comparable');
  initMetadataForClass(Number_0, 'Number');
  initMetadataForClass(Exception, 'Exception', Exception$Exception_init_$Create$, Error);
  initMetadataForClass(RuntimeException, 'RuntimeException', RuntimeException$RuntimeException_init_$Create$, Exception);
  initMetadataForClass(UnsupportedOperationException, 'UnsupportedOperationException', UnsupportedOperationException$UnsupportedOperationException_init_$Create$, RuntimeException);
  initMetadataForClass(IllegalArgumentException, 'IllegalArgumentException', IllegalArgumentException$IllegalArgumentException_init_$Create$, RuntimeException);
  initMetadataForClass(NoSuchElementException, 'NoSuchElementException', NoSuchElementException$NoSuchElementException_init_$Create$, RuntimeException);
  initMetadataForClass(IndexOutOfBoundsException, 'IndexOutOfBoundsException', IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$, RuntimeException);
  initMetadataForClass(IllegalStateException, 'IllegalStateException', IllegalStateException$IllegalStateException_init_$Create$, RuntimeException);
  initMetadataForClass(ConcurrentModificationException, 'ConcurrentModificationException', ConcurrentModificationException$ConcurrentModificationException_init_$Create$, RuntimeException);
  initMetadataForClass(ArithmeticException, 'ArithmeticException', ArithmeticException$ArithmeticException_init_$Create$, RuntimeException);
  initMetadataForClass(Error_0, 'Error', Error$Error_init_$Create$, Error);
  initMetadataForClass(NumberFormatException, 'NumberFormatException', NumberFormatException$NumberFormatException_init_$Create$, IllegalArgumentException);
  initMetadataForClass(NoClassDefFoundError, 'NoClassDefFoundError', VOID, Error_0);
  initMetadataForClass(ExceptionInInitializerError, 'ExceptionInInitializerError', VOID, Error_0);
  initMetadataForClass(NullPointerException, 'NullPointerException', NullPointerException$NullPointerException_init_$Create$, RuntimeException);
  initMetadataForClass(ClassCastException, 'ClassCastException', ClassCastException$ClassCastException_init_$Create$, RuntimeException);
  initMetadataForClass(KTypeImpl, 'KTypeImpl');
  initMetadataForCompanion(Char$Companion);
  initMetadataForClass(Char, 'Char', VOID, VOID, [Comparable]);
  initMetadataForInterface(Collection, 'Collection');
  initMetadataForInterface(KtSet, 'Set', VOID, VOID, [Collection]);
  initMetadataForInterface(KtList, 'List', VOID, VOID, [Collection]);
  initMetadataForInterface(Map$Entry, 'Entry');
  initMetadataForInterface(KtMap, 'Map');
  initMetadataForInterface(KtMutableSet, 'MutableSet', VOID, VOID, [KtSet, Collection]);
  initMetadataForInterface(KtMutableList, 'MutableList', VOID, VOID, [KtList, Collection]);
  initMetadataForInterface(KtMutableMap, 'MutableMap', VOID, VOID, [KtMap]);
  initMetadataForCompanion(Enum$Companion);
  initMetadataForClass(Enum, 'Enum', VOID, VOID, [Comparable]);
  initMetadataForCompanion(Long$Companion);
  initMetadataForClass(Long, 'Long', VOID, Number_0, [Comparable]);
  initMetadataForInterface(FunctionAdapter, 'FunctionAdapter');
  initMetadataForClass(arrayIterator$1);
  initMetadataForClass(ToStringTableEntry, 'ToStringTableEntry');
  initMetadataForObject(ByteCompanionObject, 'ByteCompanionObject');
  initMetadataForObject(ShortCompanionObject, 'ShortCompanionObject');
  initMetadataForObject(IntCompanionObject, 'IntCompanionObject');
  initMetadataForObject(FloatCompanionObject, 'FloatCompanionObject');
  initMetadataForObject(DoubleCompanionObject, 'DoubleCompanionObject');
  initMetadataForObject(StringCompanionObject, 'StringCompanionObject');
  initMetadataForObject(BooleanCompanionObject, 'BooleanCompanionObject');
  initMetadataForObject(Digit, 'Digit');
  initMetadataForInterface(Comparator, 'Comparator');
  initMetadataForObject(Unit, 'Unit');
  initMetadataForClass(AbstractCollection, 'AbstractCollection', VOID, VOID, [Collection]);
  initMetadataForClass(AbstractMutableCollection, 'AbstractMutableCollection', VOID, AbstractCollection, [Collection]);
  initMetadataForClass(AbstractMutableList$IteratorImpl, 'IteratorImpl');
  initMetadataForClass(AbstractMutableList, 'AbstractMutableList', VOID, AbstractMutableCollection, [KtMutableList]);
  initMetadataForClass(AbstractMap, 'AbstractMap', VOID, VOID, [KtMap]);
  initMetadataForClass(AbstractMutableMap, 'AbstractMutableMap', VOID, AbstractMap, [KtMutableMap]);
  initMetadataForClass(AbstractMutableSet, 'AbstractMutableSet', VOID, AbstractMutableCollection, [KtMutableSet]);
  initMetadataForCompanion(ArrayList$Companion);
  initMetadataForClass(ArrayList, 'ArrayList', ArrayList$ArrayList_init_$Create$, AbstractMutableList, [KtMutableList]);
  initMetadataForClass(HashMap, 'HashMap', HashMap$HashMap_init_$Create$, AbstractMutableMap, [KtMutableMap]);
  initMetadataForClass(HashMapKeys, 'HashMapKeys', VOID, AbstractMutableSet, [KtMutableSet]);
  initMetadataForClass(HashMapValues, 'HashMapValues', VOID, AbstractMutableCollection, [Collection]);
  initMetadataForClass(HashMapEntrySetBase, 'HashMapEntrySetBase', VOID, AbstractMutableSet, [KtMutableSet]);
  initMetadataForClass(HashMapEntrySet, 'HashMapEntrySet', VOID, HashMapEntrySetBase);
  initMetadataForClass(HashMapKeysDefault$iterator$1);
  initMetadataForClass(HashMapKeysDefault, 'HashMapKeysDefault', VOID, AbstractMutableSet);
  initMetadataForClass(HashMapValuesDefault$iterator$1);
  initMetadataForClass(HashMapValuesDefault, 'HashMapValuesDefault', VOID, AbstractMutableCollection);
  initMetadataForClass(HashSet, 'HashSet', HashSet$HashSet_init_$Create$, AbstractMutableSet, [KtMutableSet]);
  initMetadataForCompanion(InternalHashMap$Companion);
  initMetadataForClass(InternalHashMap$Itr, 'Itr');
  initMetadataForClass(InternalHashMap$KeysItr, 'KeysItr', VOID, InternalHashMap$Itr);
  initMetadataForClass(InternalHashMap$ValuesItr, 'ValuesItr', VOID, InternalHashMap$Itr);
  initMetadataForClass(InternalHashMap$EntriesItr, 'EntriesItr', VOID, InternalHashMap$Itr);
  initMetadataForClass(InternalHashMap$EntryRef, 'EntryRef', VOID, VOID, [Map$Entry]);
  function containsAllEntries(m) {
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.all' call
      var tmp;
      if (isInterface(m, Collection)) {
        tmp = m.r();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = true;
        break $l$block_0;
      }
      var _iterator__ex2g4s = m.t();
      while (_iterator__ex2g4s.u()) {
        var element = _iterator__ex2g4s.v();
        // Inline function 'kotlin.js.unsafeCast' call
        // Inline function 'kotlin.js.asDynamic' call
        var entry = element;
        var tmp_0;
        if (!(entry == null) && isInterface(entry, Map$Entry)) {
          tmp_0 = this.c7(entry);
        } else {
          tmp_0 = false;
        }
        if (!tmp_0) {
          tmp$ret$0 = false;
          break $l$block_0;
        }
      }
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  }
  initMetadataForInterface(InternalMap, 'InternalMap');
  initMetadataForClass(InternalHashMap, 'InternalHashMap', InternalHashMap$InternalHashMap_init_$Create$, VOID, [InternalMap]);
  initMetadataForClass(LinkedHashMap, 'LinkedHashMap', LinkedHashMap$LinkedHashMap_init_$Create$, HashMap, [KtMutableMap]);
  initMetadataForClass(LinkedHashSet, 'LinkedHashSet', LinkedHashSet$LinkedHashSet_init_$Create$, HashSet, [KtMutableSet]);
  initMetadataForInterface(Continuation, 'Continuation');
  initMetadataForClass(InterceptedCoroutine, 'InterceptedCoroutine', VOID, VOID, [Continuation]);
  initMetadataForClass(CoroutineImpl, 'CoroutineImpl', VOID, InterceptedCoroutine, [Continuation]);
  initMetadataForObject(CompletedContinuation, 'CompletedContinuation', VOID, VOID, [Continuation]);
  initMetadataForClass(createSimpleCoroutineForSuspendFunction$1, VOID, VOID, CoroutineImpl);
  initMetadataForClass(NoWhenBranchMatchedException, 'NoWhenBranchMatchedException', NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$, RuntimeException);
  initMetadataForClass(AssertionError, 'AssertionError', AssertionError$AssertionError_init_$Create$, Error_0);
  initMetadataForInterface(KClass, 'KClass');
  initMetadataForClass(KClassImpl, 'KClassImpl', VOID, VOID, [KClass]);
  initMetadataForObject(NothingKClassImpl, 'NothingKClassImpl', VOID, KClassImpl);
  initMetadataForClass(PrimitiveKClassImpl, 'PrimitiveKClassImpl', VOID, KClassImpl);
  initMetadataForClass(SimpleKClassImpl, 'SimpleKClassImpl', VOID, KClassImpl);
  initMetadataForInterface(KProperty1, 'KProperty1');
  initMetadataForObject(PrimitiveClasses, 'PrimitiveClasses');
  initMetadataForClass(CharacterCodingException, 'CharacterCodingException', CharacterCodingException$CharacterCodingException_init_$Create$, Exception);
  initMetadataForClass(StringBuilder, 'StringBuilder', StringBuilder$StringBuilder_init_$Create$_0, VOID, [CharSequence]);
  initMetadataForClass(sam$kotlin_Comparator$0, 'sam$kotlin_Comparator$0', VOID, VOID, [Comparator, FunctionAdapter]);
  initMetadataForClass(DurationUnit, 'DurationUnit', VOID, Enum);
  initMetadataForClass(AbstractList$IteratorImpl, 'IteratorImpl');
  initMetadataForCompanion(AbstractList$Companion);
  initMetadataForClass(AbstractList, 'AbstractList', VOID, AbstractCollection, [KtList]);
  initMetadataForClass(AbstractMap$keys$1$iterator$1);
  initMetadataForClass(AbstractMap$values$1$iterator$1);
  initMetadataForCompanion(AbstractMap$Companion);
  initMetadataForClass(AbstractSet, 'AbstractSet', VOID, AbstractCollection, [KtSet]);
  initMetadataForClass(AbstractMap$keys$1, VOID, VOID, AbstractSet);
  initMetadataForClass(AbstractMap$values$1, VOID, VOID, AbstractCollection);
  initMetadataForCompanion(AbstractSet$Companion);
  initMetadataForObject(EmptyList, 'EmptyList', VOID, VOID, [KtList]);
  initMetadataForObject(EmptyIterator, 'EmptyIterator');
  initMetadataForClass(IndexedValue, 'IndexedValue');
  initMetadataForClass(IndexingIterable, 'IndexingIterable');
  initMetadataForClass(IndexingIterator, 'IndexingIterator');
  initMetadataForInterface(MapWithDefault, 'MapWithDefault', VOID, VOID, [KtMap]);
  initMetadataForObject(EmptyMap, 'EmptyMap', VOID, VOID, [KtMap]);
  initMetadataForClass(IntIterator, 'IntIterator');
  initMetadataForObject(EmptySet, 'EmptySet', VOID, VOID, [KtSet]);
  initMetadataForObject(ContinuationInterceptor$Key, 'Key');
  function releaseInterceptedContinuation(continuation) {
  }
  initMetadataForInterface(ContinuationInterceptor, 'ContinuationInterceptor');
  initMetadataForObject(EmptyCoroutineContext, 'EmptyCoroutineContext');
  initMetadataForClass(CoroutineSingletons, 'CoroutineSingletons', VOID, Enum);
  initMetadataForClass(EnumEntriesList, 'EnumEntriesList', VOID, AbstractList, [KtList]);
  initMetadataForCompanion(IntRange$Companion);
  initMetadataForClass(IntProgression, 'IntProgression');
  function contains(value) {
    return compareTo(value, this.jb()) >= 0 && compareTo(value, this.kb()) <= 0;
  }
  initMetadataForInterface(ClosedRange, 'ClosedRange');
  initMetadataForClass(IntRange, 'IntRange', VOID, IntProgression, [ClosedRange]);
  initMetadataForClass(IntProgressionIterator, 'IntProgressionIterator', VOID, IntIterator);
  initMetadataForCompanion(IntProgression$Companion);
  initMetadataForInterface(KTypeParameter, 'KTypeParameter');
  initMetadataForObject(LinesIterator$State, 'State');
  initMetadataForClass(LinesIterator, 'LinesIterator');
  initMetadataForClass(lineSequence$$inlined$Sequence$1);
  initMetadataForCompanion(Duration$Companion);
  initMetadataForClass(Duration, 'Duration', VOID, VOID, [Comparable]);
  initMetadataForCompanion(LongParser$Companion);
  initMetadataForClass(LongParser, 'LongParser');
  initMetadataForObject(FractionalParser, 'FractionalParser');
  initMetadataForCompanion(Instant$Companion);
  initMetadataForClass(Instant, 'Instant', VOID, VOID, [Comparable]);
  initMetadataForClass(InstantParseResult$Success, 'Success');
  initMetadataForClass(InstantParseResult$Failure, 'Failure');
  initMetadataForCompanion(UnboundLocalDateTime$Companion);
  initMetadataForClass(UnboundLocalDateTime, 'UnboundLocalDateTime');
  initMetadataForClass(InstantFormatException, 'InstantFormatException', VOID, IllegalArgumentException);
  initMetadataForClass(DeepRecursiveScope, 'DeepRecursiveScope', VOID, VOID, VOID, [1, 2]);
  initMetadataForClass(DeepRecursiveFunction, 'DeepRecursiveFunction');
  initMetadataForClass(DeepRecursiveScopeImpl, 'DeepRecursiveScopeImpl', VOID, DeepRecursiveScope, [Continuation], [1, 2]);
  initMetadataForClass(LazyThreadSafetyMode, 'LazyThreadSafetyMode', VOID, Enum);
  initMetadataForClass(UnsafeLazyImpl, 'UnsafeLazyImpl');
  initMetadataForObject(UNINITIALIZED_VALUE, 'UNINITIALIZED_VALUE');
  initMetadataForCompanion(Result$Companion);
  initMetadataForClass(Result$Failure, 'Failure');
  initMetadataForClass(Result, 'Result');
  initMetadataForClass(NotImplementedError, 'NotImplementedError', NotImplementedError, Error_0);
  initMetadataForClass(Pair, 'Pair');
  initMetadataForClass(Triple, 'Triple');
  initMetadataForCompanion(Uuid$Companion);
  initMetadataForClass(Uuid, 'Uuid', VOID, VOID, [Comparable]);
  initMetadataForCompanion(UByte$Companion);
  initMetadataForClass(UByte, 'UByte', VOID, VOID, [Comparable]);
  initMetadataForClass(UByteArray$Iterator, 'Iterator');
  initMetadataForClass(UByteArray, 'UByteArray', VOID, VOID, [Collection]);
  initMetadataForCompanion(UInt$Companion);
  initMetadataForClass(UInt, 'UInt', VOID, VOID, [Comparable]);
  initMetadataForClass(UIntArray$Iterator, 'Iterator');
  initMetadataForClass(UIntArray, 'UIntArray', VOID, VOID, [Collection]);
  initMetadataForCompanion(ULong$Companion);
  initMetadataForClass(ULong, 'ULong', VOID, VOID, [Comparable]);
  initMetadataForClass(ULongArray$Iterator, 'Iterator');
  initMetadataForClass(ULongArray, 'ULongArray', VOID, VOID, [Collection]);
  initMetadataForCompanion(UShort$Companion);
  initMetadataForClass(UShort, 'UShort', VOID, VOID, [Comparable]);
  initMetadataForClass(UShortArray$Iterator, 'Iterator');
  initMetadataForClass(UShortArray, 'UShortArray', VOID, VOID, [Collection]);
  //endregion
  function CharSequence() {
  }
  function Comparable() {
  }
  function Number_0() {
  }
  function UnsupportedOperationException$UnsupportedOperationException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    UnsupportedOperationException.call($this);
    return $this;
  }
  function UnsupportedOperationException$UnsupportedOperationException_init_$Create$() {
    var tmp = UnsupportedOperationException$UnsupportedOperationException_init_$Init$(objectCreate(protoOf(UnsupportedOperationException)));
    captureStack(tmp, UnsupportedOperationException$UnsupportedOperationException_init_$Create$);
    return tmp;
  }
  function UnsupportedOperationException$UnsupportedOperationException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    UnsupportedOperationException.call($this);
    return $this;
  }
  function UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0(message) {
    var tmp = UnsupportedOperationException$UnsupportedOperationException_init_$Init$_0(message, objectCreate(protoOf(UnsupportedOperationException)));
    captureStack(tmp, UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0);
    return tmp;
  }
  function UnsupportedOperationException() {
    captureStack(this, UnsupportedOperationException);
  }
  function IllegalArgumentException$IllegalArgumentException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    IllegalArgumentException.call($this);
    return $this;
  }
  function IllegalArgumentException$IllegalArgumentException_init_$Create$() {
    var tmp = IllegalArgumentException$IllegalArgumentException_init_$Init$(objectCreate(protoOf(IllegalArgumentException)));
    captureStack(tmp, IllegalArgumentException$IllegalArgumentException_init_$Create$);
    return tmp;
  }
  function IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    IllegalArgumentException.call($this);
    return $this;
  }
  function IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message) {
    var tmp = IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, objectCreate(protoOf(IllegalArgumentException)));
    captureStack(tmp, IllegalArgumentException$IllegalArgumentException_init_$Create$_0);
    return tmp;
  }
  function IllegalArgumentException$IllegalArgumentException_init_$Init$_1(message, cause, $this) {
    RuntimeException$RuntimeException_init_$Init$_1(message, cause, $this);
    IllegalArgumentException.call($this);
    return $this;
  }
  function IllegalArgumentException$IllegalArgumentException_init_$Create$_1(message, cause) {
    var tmp = IllegalArgumentException$IllegalArgumentException_init_$Init$_1(message, cause, objectCreate(protoOf(IllegalArgumentException)));
    captureStack(tmp, IllegalArgumentException$IllegalArgumentException_init_$Create$_1);
    return tmp;
  }
  function IllegalArgumentException() {
    captureStack(this, IllegalArgumentException);
  }
  function NoSuchElementException$NoSuchElementException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    NoSuchElementException.call($this);
    return $this;
  }
  function NoSuchElementException$NoSuchElementException_init_$Create$() {
    var tmp = NoSuchElementException$NoSuchElementException_init_$Init$(objectCreate(protoOf(NoSuchElementException)));
    captureStack(tmp, NoSuchElementException$NoSuchElementException_init_$Create$);
    return tmp;
  }
  function NoSuchElementException$NoSuchElementException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    NoSuchElementException.call($this);
    return $this;
  }
  function NoSuchElementException$NoSuchElementException_init_$Create$_0(message) {
    var tmp = NoSuchElementException$NoSuchElementException_init_$Init$_0(message, objectCreate(protoOf(NoSuchElementException)));
    captureStack(tmp, NoSuchElementException$NoSuchElementException_init_$Create$_0);
    return tmp;
  }
  function NoSuchElementException() {
    captureStack(this, NoSuchElementException);
  }
  function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    IndexOutOfBoundsException.call($this);
    return $this;
  }
  function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$() {
    var tmp = IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$(objectCreate(protoOf(IndexOutOfBoundsException)));
    captureStack(tmp, IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$);
    return tmp;
  }
  function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    IndexOutOfBoundsException.call($this);
    return $this;
  }
  function IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0(message) {
    var tmp = IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Init$_0(message, objectCreate(protoOf(IndexOutOfBoundsException)));
    captureStack(tmp, IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0);
    return tmp;
  }
  function IndexOutOfBoundsException() {
    captureStack(this, IndexOutOfBoundsException);
  }
  function IllegalStateException$IllegalStateException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    IllegalStateException.call($this);
    return $this;
  }
  function IllegalStateException$IllegalStateException_init_$Create$() {
    var tmp = IllegalStateException$IllegalStateException_init_$Init$(objectCreate(protoOf(IllegalStateException)));
    captureStack(tmp, IllegalStateException$IllegalStateException_init_$Create$);
    return tmp;
  }
  function IllegalStateException$IllegalStateException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    IllegalStateException.call($this);
    return $this;
  }
  function IllegalStateException$IllegalStateException_init_$Create$_0(message) {
    var tmp = IllegalStateException$IllegalStateException_init_$Init$_0(message, objectCreate(protoOf(IllegalStateException)));
    captureStack(tmp, IllegalStateException$IllegalStateException_init_$Create$_0);
    return tmp;
  }
  function IllegalStateException() {
    captureStack(this, IllegalStateException);
  }
  function RuntimeException$RuntimeException_init_$Init$($this) {
    Exception$Exception_init_$Init$($this);
    RuntimeException.call($this);
    return $this;
  }
  function RuntimeException$RuntimeException_init_$Create$() {
    var tmp = RuntimeException$RuntimeException_init_$Init$(objectCreate(protoOf(RuntimeException)));
    captureStack(tmp, RuntimeException$RuntimeException_init_$Create$);
    return tmp;
  }
  function RuntimeException$RuntimeException_init_$Init$_0(message, $this) {
    Exception$Exception_init_$Init$_0(message, $this);
    RuntimeException.call($this);
    return $this;
  }
  function RuntimeException$RuntimeException_init_$Create$_0(message) {
    var tmp = RuntimeException$RuntimeException_init_$Init$_0(message, objectCreate(protoOf(RuntimeException)));
    captureStack(tmp, RuntimeException$RuntimeException_init_$Create$_0);
    return tmp;
  }
  function RuntimeException$RuntimeException_init_$Init$_1(message, cause, $this) {
    Exception$Exception_init_$Init$_1(message, cause, $this);
    RuntimeException.call($this);
    return $this;
  }
  function RuntimeException() {
    captureStack(this, RuntimeException);
  }
  function Exception$Exception_init_$Init$($this) {
    extendThrowable($this);
    Exception.call($this);
    return $this;
  }
  function Exception$Exception_init_$Create$() {
    var tmp = Exception$Exception_init_$Init$(objectCreate(protoOf(Exception)));
    captureStack(tmp, Exception$Exception_init_$Create$);
    return tmp;
  }
  function Exception$Exception_init_$Init$_0(message, $this) {
    extendThrowable($this, message);
    Exception.call($this);
    return $this;
  }
  function Exception$Exception_init_$Init$_1(message, cause, $this) {
    extendThrowable($this, message, cause);
    Exception.call($this);
    return $this;
  }
  function Exception() {
    captureStack(this, Exception);
  }
  function ConcurrentModificationException$ConcurrentModificationException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    ConcurrentModificationException.call($this);
    return $this;
  }
  function ConcurrentModificationException$ConcurrentModificationException_init_$Create$() {
    var tmp = ConcurrentModificationException$ConcurrentModificationException_init_$Init$(objectCreate(protoOf(ConcurrentModificationException)));
    captureStack(tmp, ConcurrentModificationException$ConcurrentModificationException_init_$Create$);
    return tmp;
  }
  function ConcurrentModificationException$ConcurrentModificationException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    ConcurrentModificationException.call($this);
    return $this;
  }
  function ConcurrentModificationException$ConcurrentModificationException_init_$Create$_0(message) {
    var tmp = ConcurrentModificationException$ConcurrentModificationException_init_$Init$_0(message, objectCreate(protoOf(ConcurrentModificationException)));
    captureStack(tmp, ConcurrentModificationException$ConcurrentModificationException_init_$Create$_0);
    return tmp;
  }
  function ConcurrentModificationException() {
    captureStack(this, ConcurrentModificationException);
  }
  function ArithmeticException$ArithmeticException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    ArithmeticException.call($this);
    return $this;
  }
  function ArithmeticException$ArithmeticException_init_$Create$() {
    var tmp = ArithmeticException$ArithmeticException_init_$Init$(objectCreate(protoOf(ArithmeticException)));
    captureStack(tmp, ArithmeticException$ArithmeticException_init_$Create$);
    return tmp;
  }
  function ArithmeticException$ArithmeticException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    ArithmeticException.call($this);
    return $this;
  }
  function ArithmeticException$ArithmeticException_init_$Create$_0(message) {
    var tmp = ArithmeticException$ArithmeticException_init_$Init$_0(message, objectCreate(protoOf(ArithmeticException)));
    captureStack(tmp, ArithmeticException$ArithmeticException_init_$Create$_0);
    return tmp;
  }
  function ArithmeticException() {
    captureStack(this, ArithmeticException);
  }
  function Error$Error_init_$Init$($this) {
    extendThrowable($this);
    Error_0.call($this);
    return $this;
  }
  function Error$Error_init_$Create$() {
    var tmp = Error$Error_init_$Init$(objectCreate(protoOf(Error_0)));
    captureStack(tmp, Error$Error_init_$Create$);
    return tmp;
  }
  function Error$Error_init_$Init$_0(message, $this) {
    extendThrowable($this, message);
    Error_0.call($this);
    return $this;
  }
  function Error$Error_init_$Init$_1(message, cause, $this) {
    extendThrowable($this, message, cause);
    Error_0.call($this);
    return $this;
  }
  function Error_0() {
    captureStack(this, Error_0);
  }
  function NumberFormatException$NumberFormatException_init_$Init$($this) {
    IllegalArgumentException$IllegalArgumentException_init_$Init$($this);
    NumberFormatException.call($this);
    return $this;
  }
  function NumberFormatException$NumberFormatException_init_$Create$() {
    var tmp = NumberFormatException$NumberFormatException_init_$Init$(objectCreate(protoOf(NumberFormatException)));
    captureStack(tmp, NumberFormatException$NumberFormatException_init_$Create$);
    return tmp;
  }
  function NumberFormatException$NumberFormatException_init_$Init$_0(message, $this) {
    IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, $this);
    NumberFormatException.call($this);
    return $this;
  }
  function NumberFormatException$NumberFormatException_init_$Create$_0(message) {
    var tmp = NumberFormatException$NumberFormatException_init_$Init$_0(message, objectCreate(protoOf(NumberFormatException)));
    captureStack(tmp, NumberFormatException$NumberFormatException_init_$Create$_0);
    return tmp;
  }
  function NumberFormatException() {
    captureStack(this, NumberFormatException);
  }
  function NoClassDefFoundError$NoClassDefFoundError_init_$Init$(message, $this) {
    Error$Error_init_$Init$_0(message, $this);
    NoClassDefFoundError.call($this);
    return $this;
  }
  function NoClassDefFoundError$NoClassDefFoundError_init_$Create$(message) {
    var tmp = NoClassDefFoundError$NoClassDefFoundError_init_$Init$(message, objectCreate(protoOf(NoClassDefFoundError)));
    captureStack(tmp, NoClassDefFoundError$NoClassDefFoundError_init_$Create$);
    return tmp;
  }
  function NoClassDefFoundError() {
    captureStack(this, NoClassDefFoundError);
  }
  function ExceptionInInitializerError$ExceptionInInitializerError_init_$Init$(cause, $this) {
    Error$Error_init_$Init$_1(null, cause, $this);
    ExceptionInInitializerError.call($this);
    return $this;
  }
  function ExceptionInInitializerError$ExceptionInInitializerError_init_$Create$(cause) {
    var tmp = ExceptionInInitializerError$ExceptionInInitializerError_init_$Init$(cause, objectCreate(protoOf(ExceptionInInitializerError)));
    captureStack(tmp, ExceptionInInitializerError$ExceptionInInitializerError_init_$Create$);
    return tmp;
  }
  function ExceptionInInitializerError() {
    captureStack(this, ExceptionInInitializerError);
  }
  function NullPointerException$NullPointerException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    NullPointerException.call($this);
    return $this;
  }
  function NullPointerException$NullPointerException_init_$Create$() {
    var tmp = NullPointerException$NullPointerException_init_$Init$(objectCreate(protoOf(NullPointerException)));
    captureStack(tmp, NullPointerException$NullPointerException_init_$Create$);
    return tmp;
  }
  function NullPointerException() {
    captureStack(this, NullPointerException);
  }
  function ClassCastException$ClassCastException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    ClassCastException.call($this);
    return $this;
  }
  function ClassCastException$ClassCastException_init_$Create$() {
    var tmp = ClassCastException$ClassCastException_init_$Init$(objectCreate(protoOf(ClassCastException)));
    captureStack(tmp, ClassCastException$ClassCastException_init_$Create$);
    return tmp;
  }
  function ClassCastException() {
    captureStack(this, ClassCastException);
  }
  function staticInitializationFailure(reason, className) {
    if (reason instanceof Error_0)
      throw reason;
    else {
      if (reason == null) {
        var tmp;
        if (className == null) {
          tmp = null;
        } else {
          // Inline function 'kotlin.let' call
          tmp = 'class ' + className;
        }
        var tmp2_elvis_lhs = tmp;
        var message = 'Could not initialize ' + (tmp2_elvis_lhs == null ? 'file' : tmp2_elvis_lhs);
        throw NoClassDefFoundError$NoClassDefFoundError_init_$Create$(message);
      } else {
        throw ExceptionInInitializerError$ExceptionInInitializerError_init_$Create$(reason);
      }
    }
  }
  function KTypeImpl(classifier, arguments_0, isMarkedNullable) {
    this.g_1 = classifier;
    this.h_1 = arguments_0;
    this.i_1 = isMarkedNullable;
  }
  protoOf(KTypeImpl).j = function () {
    return this.g_1;
  };
  protoOf(KTypeImpl).k = function () {
    return this.h_1;
  };
  protoOf(KTypeImpl).l = function () {
    return this.i_1;
  };
  protoOf(KTypeImpl).equals = function (other) {
    var tmp;
    var tmp_0;
    var tmp_1;
    if (other instanceof KTypeImpl) {
      tmp_1 = equals(this.g_1, other.g_1);
    } else {
      tmp_1 = false;
    }
    if (tmp_1) {
      tmp_0 = equals(this.h_1, other.h_1);
    } else {
      tmp_0 = false;
    }
    if (tmp_0) {
      tmp = this.i_1 === other.i_1;
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(KTypeImpl).hashCode = function () {
    // Inline function 'kotlin.hashCode' call
    var tmp0_safe_receiver = this.g_1;
    var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : hashCode_0(tmp0_safe_receiver);
    var tmp$ret$0 = tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
    return imul(imul(tmp$ret$0, 31) + hashCode_0(this.h_1) | 0, 31) + getBooleanHashCode(this.i_1) | 0;
  };
  protoOf(KTypeImpl).toString = function () {
    var tmp0_subject = this.g_1;
    var tmp;
    if (!(tmp0_subject == null) && isInterface(tmp0_subject, KClass)) {
      var tmp1_elvis_lhs = this.g_1.n();
      tmp = tmp1_elvis_lhs == null ? this.g_1.o() : tmp1_elvis_lhs;
    } else {
      if (!(tmp0_subject == null) && isInterface(tmp0_subject, KTypeParameter)) {
        tmp = this.g_1.m();
      } else {
        tmp = null;
      }
    }
    var tmp2_elvis_lhs = tmp;
    var tmp_0;
    if (tmp2_elvis_lhs == null) {
      return '???';
    } else {
      tmp_0 = tmp2_elvis_lhs;
    }
    var classifierString = tmp_0;
    // Inline function 'kotlin.text.buildString' call
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$_0();
    this_0.q(classifierString);
    // Inline function 'kotlin.collections.isNotEmpty' call
    if (!this.h_1.r()) {
      this_0.s(Char$__init__impl__fq95zl(60));
      var iterator = this.h_1.t();
      var index = 0;
      while (iterator.u()) {
        var index_0 = index;
        index = index + 1 | 0;
        var argument = iterator.v();
        if (index_0 > 0) {
          this_0.q(', ');
        }
        this_0.w(argument);
      }
      this_0.s(Char$__init__impl__fq95zl(62));
    }
    if (this.i_1) {
      this_0.s(Char$__init__impl__fq95zl(63));
    }
    return this_0.toString();
  };
  function isWhitespace(_this__u8e3s4) {
    // Inline function 'kotlin.code' call
    var tmp$ret$0 = Char$toInt_impl_972ymf(_this__u8e3s4);
    return isWhitespaceImpl(tmp$ret$0);
  }
  function get_indices(_this__u8e3s4) {
    return new IntRange(0, get_lastIndex(_this__u8e3s4));
  }
  function indexOf(_this__u8e3s4, element) {
    if (element == null) {
      var inductionVariable = 0;
      var last = _this__u8e3s4.length - 1 | 0;
      if (inductionVariable <= last)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          if (_this__u8e3s4[index] == null) {
            return index;
          }
        }
         while (inductionVariable <= last);
    } else {
      var inductionVariable_0 = 0;
      var last_0 = _this__u8e3s4.length - 1 | 0;
      if (inductionVariable_0 <= last_0)
        do {
          var index_0 = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + 1 | 0;
          if (equals(element, _this__u8e3s4[index_0])) {
            return index_0;
          }
        }
         while (inductionVariable_0 <= last_0);
    }
    return -1;
  }
  function get_lastIndex(_this__u8e3s4) {
    return _this__u8e3s4.length - 1 | 0;
  }
  function get_lastIndex_0(_this__u8e3s4) {
    return _this__u8e3s4.length - 1 | 0;
  }
  function joinToString(_this__u8e3s4, separator, prefix, postfix, limit, truncated, transform) {
    separator = separator === VOID ? ', ' : separator;
    prefix = prefix === VOID ? '' : prefix;
    postfix = postfix === VOID ? '' : postfix;
    limit = limit === VOID ? -1 : limit;
    truncated = truncated === VOID ? '...' : truncated;
    transform = transform === VOID ? null : transform;
    return joinTo(_this__u8e3s4, StringBuilder$StringBuilder_init_$Create$_0(), separator, prefix, postfix, limit, truncated, transform).toString();
  }
  function joinTo(_this__u8e3s4, buffer, separator, prefix, postfix, limit, truncated, transform) {
    separator = separator === VOID ? ', ' : separator;
    prefix = prefix === VOID ? '' : prefix;
    postfix = postfix === VOID ? '' : postfix;
    limit = limit === VOID ? -1 : limit;
    truncated = truncated === VOID ? '...' : truncated;
    transform = transform === VOID ? null : transform;
    buffer.x(prefix);
    var count = 0;
    var inductionVariable = 0;
    var last = _this__u8e3s4.length;
    $l$loop: while (inductionVariable < last) {
      var element = _this__u8e3s4[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      count = count + 1 | 0;
      if (count > 1) {
        buffer.x(separator);
      }
      if (limit < 0 || count <= limit) {
        appendElement(buffer, element, transform);
      } else
        break $l$loop;
    }
    if (limit >= 0 && count > limit) {
      buffer.x(truncated);
    }
    buffer.x(postfix);
    return buffer;
  }
  function get_indices_0(_this__u8e3s4) {
    return new IntRange(0, get_lastIndex_1(_this__u8e3s4));
  }
  function toList(_this__u8e3s4) {
    switch (_this__u8e3s4.length) {
      case 0:
        var tmp = emptyList();
        break;
      case 1:
        tmp = listOf(_this__u8e3s4[0]);
        break;
      default:
        // Inline function 'kotlin.collections.copyOf' call

        // Inline function 'kotlin.collections.copyOf' call

        // Inline function 'kotlin.js.asDynamic' call

        var tmp$ret$0 = _this__u8e3s4.slice();
        tmp = asList(tmp$ret$0);
        break;
    }
    return tmp;
  }
  function withIndex(_this__u8e3s4) {
    return new IndexingIterable(withIndex$lambda(_this__u8e3s4));
  }
  function toSet(_this__u8e3s4) {
    switch (_this__u8e3s4.length) {
      case 0:
        return emptySet();
      case 1:
        return setOf(_this__u8e3s4[0]);
      default:
        return toCollection(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$_1(mapCapacity(_this__u8e3s4.length)));
    }
  }
  function get_lastIndex_1(_this__u8e3s4) {
    return _this__u8e3s4.length - 1 | 0;
  }
  function toCollection(_this__u8e3s4, destination) {
    var inductionVariable = 0;
    var last = _this__u8e3s4.length;
    while (inductionVariable < last) {
      var item = _this__u8e3s4[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      destination.y(item);
    }
    return destination;
  }
  function single(_this__u8e3s4) {
    switch (_this__u8e3s4.length) {
      case 0:
        throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Array is empty.');
      case 1:
        var tmp = _this__u8e3s4[0];
        break;
      default:
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Array has more than one element.');
    }
    return tmp;
  }
  function getOrNull(_this__u8e3s4, index) {
    return (0 <= index ? index <= (_this__u8e3s4.length - 1 | 0) : false) ? _this__u8e3s4[index] : null;
  }
  function withIndex$lambda($this_withIndex) {
    return function () {
      return arrayIterator($this_withIndex);
    };
  }
  function joinToString_0(_this__u8e3s4, separator, prefix, postfix, limit, truncated, transform) {
    separator = separator === VOID ? ', ' : separator;
    prefix = prefix === VOID ? '' : prefix;
    postfix = postfix === VOID ? '' : postfix;
    limit = limit === VOID ? -1 : limit;
    truncated = truncated === VOID ? '...' : truncated;
    transform = transform === VOID ? null : transform;
    return joinTo_0(_this__u8e3s4, StringBuilder$StringBuilder_init_$Create$_0(), separator, prefix, postfix, limit, truncated, transform).toString();
  }
  function joinTo_0(_this__u8e3s4, buffer, separator, prefix, postfix, limit, truncated, transform) {
    separator = separator === VOID ? ', ' : separator;
    prefix = prefix === VOID ? '' : prefix;
    postfix = postfix === VOID ? '' : postfix;
    limit = limit === VOID ? -1 : limit;
    truncated = truncated === VOID ? '...' : truncated;
    transform = transform === VOID ? null : transform;
    buffer.x(prefix);
    var count = 0;
    var _iterator__ex2g4s = _this__u8e3s4.t();
    $l$loop: while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      count = count + 1 | 0;
      if (count > 1) {
        buffer.x(separator);
      }
      if (limit < 0 || count <= limit) {
        appendElement(buffer, element, transform);
      } else
        break $l$loop;
    }
    if (limit >= 0 && count > limit) {
      buffer.x(truncated);
    }
    buffer.x(postfix);
    return buffer;
  }
  function toHashSet(_this__u8e3s4) {
    return toCollection_0(_this__u8e3s4, HashSet$HashSet_init_$Create$_1(mapCapacity(collectionSizeOrDefault(_this__u8e3s4, 12))));
  }
  function toBooleanArray(_this__u8e3s4) {
    var result = booleanArray(_this__u8e3s4.z());
    var index = 0;
    var _iterator__ex2g4s = _this__u8e3s4.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      result[_unary__edvuaz] = element;
    }
    return result;
  }
  function toSet_0(_this__u8e3s4) {
    if (isInterface(_this__u8e3s4, Collection)) {
      switch (_this__u8e3s4.z()) {
        case 0:
          var tmp = emptySet();
          break;
        case 1:
          var tmp_0;
          if (isInterface(_this__u8e3s4, KtList)) {
            tmp_0 = _this__u8e3s4.a1(0);
          } else {
            tmp_0 = _this__u8e3s4.t().v();
          }

          tmp = setOf(tmp_0);
          break;
        default:
          tmp = toCollection_0(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$_1(mapCapacity(_this__u8e3s4.z())));
          break;
      }
      return tmp;
    }
    return optimizeReadOnlySet(toCollection_0(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$()));
  }
  function distinct(_this__u8e3s4) {
    return toList_0(toMutableSet(_this__u8e3s4));
  }
  function plus(_this__u8e3s4, elements) {
    if (isInterface(elements, Collection)) {
      var result = ArrayList$ArrayList_init_$Create$_0(_this__u8e3s4.z() + elements.z() | 0);
      result.e1(_this__u8e3s4);
      result.e1(elements);
      return result;
    } else {
      var result_0 = ArrayList$ArrayList_init_$Create$_1(_this__u8e3s4);
      addAll_0(result_0, elements);
      return result_0;
    }
  }
  function sortedWith(_this__u8e3s4, comparator) {
    if (isInterface(_this__u8e3s4, Collection)) {
      if (_this__u8e3s4.z() <= 1)
        return toList_0(_this__u8e3s4);
      // Inline function 'kotlin.collections.toTypedArray' call
      var tmp = copyToArray(_this__u8e3s4);
      // Inline function 'kotlin.apply' call
      var this_0 = isArray(tmp) ? tmp : THROW_CCE();
      sortWith(this_0, comparator);
      return asList(this_0);
    }
    // Inline function 'kotlin.apply' call
    var this_1 = toMutableList(_this__u8e3s4);
    sortWith_0(this_1, comparator);
    return this_1;
  }
  function getOrNull_0(_this__u8e3s4, index) {
    return (0 <= index ? index < _this__u8e3s4.z() : false) ? _this__u8e3s4.a1(index) : null;
  }
  function toCollection_0(_this__u8e3s4, destination) {
    var _iterator__ex2g4s = _this__u8e3s4.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      destination.y(item);
    }
    return destination;
  }
  function toList_0(_this__u8e3s4) {
    if (isInterface(_this__u8e3s4, Collection)) {
      switch (_this__u8e3s4.z()) {
        case 0:
          var tmp = emptyList();
          break;
        case 1:
          var tmp_0;
          if (isInterface(_this__u8e3s4, KtList)) {
            tmp_0 = _this__u8e3s4.a1(0);
          } else {
            tmp_0 = _this__u8e3s4.t().v();
          }

          tmp = listOf(tmp_0);
          break;
        default:
          tmp = toMutableList_0(_this__u8e3s4);
          break;
      }
      return tmp;
    }
    return optimizeReadOnlyList(toMutableList(_this__u8e3s4));
  }
  function toMutableSet(_this__u8e3s4) {
    var tmp;
    if (isInterface(_this__u8e3s4, Collection)) {
      tmp = LinkedHashSet$LinkedHashSet_init_$Create$_0(_this__u8e3s4);
    } else {
      tmp = toCollection_0(_this__u8e3s4, LinkedHashSet$LinkedHashSet_init_$Create$());
    }
    return tmp;
  }
  function toMutableList(_this__u8e3s4) {
    if (isInterface(_this__u8e3s4, Collection))
      return toMutableList_0(_this__u8e3s4);
    return toCollection_0(_this__u8e3s4, ArrayList$ArrayList_init_$Create$());
  }
  function toMutableList_0(_this__u8e3s4) {
    return ArrayList$ArrayList_init_$Create$_1(_this__u8e3s4);
  }
  function last(_this__u8e3s4) {
    if (_this__u8e3s4.r())
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0('List is empty.');
    return _this__u8e3s4.a1(get_lastIndex_2(_this__u8e3s4));
  }
  function singleOrNull(_this__u8e3s4) {
    return _this__u8e3s4.z() === 1 ? _this__u8e3s4.a1(0) : null;
  }
  function lastOrNull(_this__u8e3s4) {
    return _this__u8e3s4.r() ? null : _this__u8e3s4.a1(_this__u8e3s4.z() - 1 | 0);
  }
  function minOrNull(_this__u8e3s4) {
    var iterator = _this__u8e3s4.t();
    if (!iterator.u())
      return null;
    var min = iterator.v();
    while (iterator.u()) {
      var e = iterator.v();
      if (compareTo(min, e) > 0)
        min = e;
    }
    return min;
  }
  function until(_this__u8e3s4, to) {
    if (to <= -2147483648)
      return IntRange$Companion$getInstance().f1_1;
    return numberRangeToNumber(_this__u8e3s4, to - 1 | 0);
  }
  function downTo(_this__u8e3s4, to) {
    return IntProgression$Companion$instance.g1(_this__u8e3s4, to, -1);
  }
  function coerceAtMost(_this__u8e3s4, maximumValue) {
    return _this__u8e3s4 > maximumValue ? maximumValue : _this__u8e3s4;
  }
  function coerceAtLeast(_this__u8e3s4, minimumValue) {
    return _this__u8e3s4 < minimumValue ? minimumValue : _this__u8e3s4;
  }
  function step(_this__u8e3s4, step) {
    checkStepIsPositive(step > 0, step);
    return IntProgression$Companion$instance.g1(_this__u8e3s4.h1_1, _this__u8e3s4.i1_1, _this__u8e3s4.j1_1 > 0 ? step : -step | 0);
  }
  function coerceIn(_this__u8e3s4, minimumValue, maximumValue) {
    if (compare(minimumValue, maximumValue) > 0)
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Cannot coerce value to an empty range: maximum ' + maximumValue.toString() + ' is less than minimum ' + minimumValue.toString() + '.');
    if (compare(_this__u8e3s4, minimumValue) < 0)
      return minimumValue;
    if (compare(_this__u8e3s4, maximumValue) > 0)
      return maximumValue;
    return _this__u8e3s4;
  }
  function coerceAtLeast_0(_this__u8e3s4, minimumValue) {
    return compare(_this__u8e3s4, minimumValue) < 0 ? minimumValue : _this__u8e3s4;
  }
  function coerceAtMost_0(_this__u8e3s4, maximumValue) {
    return compare(_this__u8e3s4, maximumValue) > 0 ? maximumValue : _this__u8e3s4;
  }
  function contains_0(_this__u8e3s4, value) {
    // Inline function 'kotlin.let' call
    var it = toIntExactOrNull(value);
    return !(it == null) ? _this__u8e3s4.k1(it) : false;
  }
  function toIntExactOrNull(_this__u8e3s4) {
    return (compare(new Long(-2147483648, -1), _this__u8e3s4) <= 0 ? compare(_this__u8e3s4, new Long(2147483647, 0)) <= 0 : false) ? convertToInt(_this__u8e3s4) : null;
  }
  function toList_1(_this__u8e3s4) {
    var it = _this__u8e3s4.t();
    if (!it.u())
      return emptyList();
    var element = it.v();
    if (!it.u())
      return listOf(element);
    var dst = ArrayList$ArrayList_init_$Create$();
    dst.y(element);
    while (it.u()) {
      dst.y(it.v());
    }
    return dst;
  }
  function single_0(_this__u8e3s4) {
    switch (charSequenceLength(_this__u8e3s4)) {
      case 0:
        throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Char sequence is empty.');
      case 1:
        var tmp = charSequenceGet(_this__u8e3s4, 0);
        break;
      default:
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Char sequence has more than one element.');
    }
    return tmp;
  }
  function drop(_this__u8e3s4, n) {
    // Inline function 'kotlin.require' call
    if (!(n >= 0)) {
      var message = 'Requested character count ' + n + ' is less than zero.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    return substring(_this__u8e3s4, coerceAtMost(n, _this__u8e3s4.length));
  }
  var Char$Companion$instance;
  function Char$Companion$getInstance() {
    Char$static_init();
    return Char$Companion$instance;
  }
  var Char$static_init_state;
  function Char$static_init() {
    var state = Char$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Char);
    }
    Char$static_init_state = 0;
    try {
      if (Char$Companion$instance == null)
        new Char$Companion();
    } catch ($p) {
      var reason = $p;
      Char$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function Char$__init__impl__fq95zl(value) {
    Char$static_init();
    return value;
  }
  function Char$_get_value__jhhj6a($this) {
    return $this;
  }
  function Char$__init__impl__fq95zl_0(code) {
    Char$static_init();
    // Inline function 'kotlin.UShort.toInt' call
    var tmp$ret$0 = UShort$__get_data__impl__lsr6bz(code) & 65535;
    return Char$__init__impl__fq95zl(tmp$ret$0);
  }
  function Char$compareTo_impl_dm7mnv($this, other) {
    return Char$_get_value__jhhj6a($this) - Char$_get_value__jhhj6a(other) | 0;
  }
  function Char$compareTo_impl_dm7mnv_0($this, other) {
    var tmp = ensureNotNull(other);
    return Char$compareTo_impl_dm7mnv($this.l1_1, tmp instanceof Char ? tmp.l1_1 : THROW_CCE());
  }
  function Char$minus_impl_uffpsb($this, other) {
    return Char$_get_value__jhhj6a($this) - Char$_get_value__jhhj6a(other) | 0;
  }
  function Char$toInt_impl_972ymf($this) {
    return Char$_get_value__jhhj6a($this);
  }
  function toString($this) {
    // Inline function 'kotlin.js.unsafeCast' call
    return String.fromCharCode(Char$_get_value__jhhj6a($this));
  }
  function Char$equals_impl_ep056o($this, other) {
    if (!(other instanceof Char))
      return false;
    return Char$_get_value__jhhj6a($this) === Char$_get_value__jhhj6a(other.l1_1);
  }
  function Char$hashCode_impl_sv5zx8($this) {
    return Char$_get_value__jhhj6a($this);
  }
  function Char$Companion() {
    Char$Companion$instance = this;
    this.m1_1 = Char$__init__impl__fq95zl(0);
    this.n1_1 = Char$__init__impl__fq95zl(65535);
    this.o1_1 = Char$__init__impl__fq95zl(55296);
    this.p1_1 = Char$__init__impl__fq95zl(56319);
    this.q1_1 = Char$__init__impl__fq95zl(56320);
    this.r1_1 = Char$__init__impl__fq95zl(57343);
    this.s1_1 = Char$__init__impl__fq95zl(55296);
    this.t1_1 = Char$__init__impl__fq95zl(57343);
    this.u1_1 = 2;
    this.v1_1 = 16;
  }
  function Char(value) {
    Char$Companion$getInstance();
    this.l1_1 = value;
  }
  protoOf(Char).w1 = function (other) {
    return Char$compareTo_impl_dm7mnv(this.l1_1, other);
  };
  protoOf(Char).d = function (other) {
    return Char$compareTo_impl_dm7mnv_0(this, other);
  };
  protoOf(Char).toString = function () {
    return toString(this.l1_1);
  };
  protoOf(Char).equals = function (other) {
    return Char$equals_impl_ep056o(this.l1_1, other);
  };
  protoOf(Char).hashCode = function () {
    return Char$hashCode_impl_sv5zx8(this.l1_1);
  };
  function Collection() {
  }
  function KtSet() {
  }
  function KtList() {
  }
  function Map$Entry() {
  }
  function KtMap() {
  }
  function KtMutableSet() {
  }
  function KtMutableList() {
  }
  function KtMutableMap() {
  }
  var Enum$Companion$instance;
  function Enum$Companion() {
  }
  function Enum(name, ordinal) {
    this.l2_1 = name;
    this.m2_1 = ordinal;
  }
  protoOf(Enum).n2 = function (other) {
    return compareTo(this.m2_1, other.m2_1);
  };
  protoOf(Enum).d = function (other) {
    var tmp = ensureNotNull(other);
    return this.n2(tmp instanceof Enum ? tmp : THROW_CCE());
  };
  protoOf(Enum).equals = function (other) {
    return this === other;
  };
  protoOf(Enum).hashCode = function () {
    return identityHashCode(this);
  };
  protoOf(Enum).toString = function () {
    return this.l2_1;
  };
  function arrayOf(elements) {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return elements;
  }
  function toString_0(_this__u8e3s4) {
    var tmp1_elvis_lhs = _this__u8e3s4 == null ? null : toString_1(_this__u8e3s4);
    return tmp1_elvis_lhs == null ? 'null' : tmp1_elvis_lhs;
  }
  function plus_0(_this__u8e3s4, other) {
    var tmp2_elvis_lhs = other == null ? null : toString_1(other);
    return (_this__u8e3s4 == null ? 'null' : _this__u8e3s4) + (tmp2_elvis_lhs == null ? 'null' : tmp2_elvis_lhs);
  }
  var Long$Companion$instance;
  function Long$Companion$getInstance() {
    Long$static_init();
    return Long$Companion$instance;
  }
  var Long$static_init_state;
  function Long$static_init() {
    var state = Long$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Long);
    }
    Long$static_init_state = 0;
    try {
      if (Long$Companion$instance == null)
        new Long$Companion();
    } catch ($p) {
      var reason = $p;
      Long$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function Long$Companion() {
    Long$Companion$instance = this;
    this.o2_1 = new Long(0, -2147483648);
    this.p2_1 = new Long(-1, 2147483647);
    this.q2_1 = 8;
    this.r2_1 = 64;
  }
  function Long(low, high) {
    Long$Companion$getInstance();
    Long$static_init();
    Number_0.call(this);
    this.s2_1 = low;
    this.t2_1 = high;
  }
  protoOf(Long).u2 = function (other) {
    return compare(this, other);
  };
  protoOf(Long).d = function (other) {
    var tmp = ensureNotNull(other);
    return this.u2(tmp instanceof Long ? tmp : THROW_CCE());
  };
  protoOf(Long).toString = function () {
    return toStringImpl(this, 10);
  };
  protoOf(Long).equals = function (other) {
    var tmp;
    if (other instanceof Long) {
      tmp = equalsLong(this, other);
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(Long).hashCode = function () {
    return hashCode(this);
  };
  protoOf(Long).valueOf = function () {
    return toNumber(this);
  };
  function FunctionAdapter() {
  }
  function arrayIterator(array) {
    return new arrayIterator$1(array);
  }
  function booleanArray(size) {
    var tmp0 = 'BooleanArray';
    // Inline function 'withType' call
    var array = fillArrayVal(Array(size), false);
    array.$type$ = tmp0;
    // Inline function 'kotlin.js.unsafeCast' call
    return array;
  }
  function fillArrayVal(array, initValue) {
    var inductionVariable = 0;
    var last = array.length - 1 | 0;
    if (inductionVariable <= last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        array[i] = initValue;
      }
       while (!(i === last));
    return array;
  }
  function charArray(size) {
    var tmp0 = 'CharArray';
    // Inline function 'withType' call
    var array = new Uint16Array(size);
    array.$type$ = tmp0;
    // Inline function 'kotlin.js.unsafeCast' call
    return array;
  }
  function longArray(size) {
    var tmp0 = 'LongArray';
    // Inline function 'withType' call
    var array = fillArrayVal(Array(size), new Long(0, 0));
    array.$type$ = tmp0;
    // Inline function 'kotlin.js.unsafeCast' call
    return array;
  }
  function charArrayOf(arr) {
    var tmp0 = 'CharArray';
    // Inline function 'withType' call
    var array = new Uint16Array(arr);
    array.$type$ = tmp0;
    // Inline function 'kotlin.js.unsafeCast' call
    return array;
  }
  function arrayIterator$1($array) {
    this.x2_1 = $array;
    this.w2_1 = 0;
  }
  protoOf(arrayIterator$1).u = function () {
    return !(this.w2_1 === this.x2_1.length);
  };
  protoOf(arrayIterator$1).v = function () {
    var tmp;
    if (!(this.w2_1 === this.x2_1.length)) {
      var _unary__edvuaz = this.w2_1;
      this.w2_1 = _unary__edvuaz + 1 | 0;
      tmp = this.x2_1[_unary__edvuaz];
    } else {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0('' + this.w2_1);
    }
    return tmp;
  };
  function get_buf() {
    _init_properties_bitUtils_kt__nfcg4k();
    return buf;
  }
  var buf;
  function get_bufFloat64() {
    _init_properties_bitUtils_kt__nfcg4k();
    return bufFloat64;
  }
  var bufFloat64;
  var bufFloat32;
  function get_bufInt32() {
    _init_properties_bitUtils_kt__nfcg4k();
    return bufInt32;
  }
  var bufInt32;
  function get_lowIndex() {
    _init_properties_bitUtils_kt__nfcg4k();
    return lowIndex;
  }
  var lowIndex;
  function get_highIndex() {
    _init_properties_bitUtils_kt__nfcg4k();
    return highIndex;
  }
  var highIndex;
  function getNumberHashCode(obj) {
    _init_properties_bitUtils_kt__nfcg4k();
    var value = isNaN_0(obj) ? NaN : obj;
    // Inline function 'kotlin.js.jsBitwiseOr' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    if ((value | 0) === value) {
      return numberToInt(value);
    }
    get_bufFloat64()[0] = value;
    return imul(get_bufInt32()[get_highIndex()], 31) + get_bufInt32()[get_lowIndex()] | 0;
  }
  var properties_initialized_bitUtils_kt_i2bo3e;
  function _init_properties_bitUtils_kt__nfcg4k() {
    var state = properties_initialized_bitUtils_kt_i2bo3e;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_bitUtils_kt_i2bo3e = 0;
    try {
      buf = new ArrayBuffer(8);
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      bufFloat64 = new Float64Array(get_buf());
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      bufFloat32 = new Float32Array(get_buf());
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      bufInt32 = new Int32Array(get_buf());
      // Inline function 'kotlin.run' call
      get_bufFloat64()[0] = -1.0;
      lowIndex = !(get_bufInt32()[0] === 0) ? 1 : 0;
      highIndex = 1 - get_lowIndex() | 0;
    } catch ($p) {
      var reason = $p;
      properties_initialized_bitUtils_kt_i2bo3e = 2;
      staticInitializationFailure(reason);
    }
  }
  function get_ONE() {
    return ONE;
  }
  var ONE;
  var MAX_VALUE;
  var MIN_VALUE;
  var ToStringTable;
  function compare(_this__u8e3s4, other) {
    if (_this__u8e3s4.t2_1 === other.t2_1) {
      return uintCompare(_this__u8e3s4.s2_1, other.s2_1);
    } else {
      return _this__u8e3s4.t2_1 < other.t2_1 ? -1 : 1;
    }
  }
  function convertToByte(_this__u8e3s4) {
    return toByte(_this__u8e3s4.s2_1);
  }
  function convertToShort(_this__u8e3s4) {
    return toShort(_this__u8e3s4.s2_1);
  }
  function convertToInt(_this__u8e3s4) {
    return _this__u8e3s4.s2_1;
  }
  function toNumber(_this__u8e3s4) {
    // Inline function 'kotlin.uintToDouble' call
    return _this__u8e3s4.t2_1 * 4.294967296E9 + (_this__u8e3s4.s2_1 >>> 0);
  }
  function toStringImpl(_this__u8e3s4, radix) {
    var low = _this__u8e3s4.s2_1;
    var high = _this__u8e3s4.t2_1;
    if (low >> 31 === high) {
      // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
      return low.toString(radix);
    } else if (((high ^ high >> 10) & -2097152) === 0) {
      // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
      return toNumber(_this__u8e3s4).toString(radix);
    } else {
      if (high >= 0) {
        return ulongToStringLarge(_this__u8e3s4, radix);
      } else {
        return '-' + ulongToStringLarge(negate(_this__u8e3s4), radix);
      }
    }
  }
  function equalsLong(_this__u8e3s4, other) {
    // Inline function 'kotlin.js.internal.boxedLong.bothZero' call
    return (_this__u8e3s4.t2_1 ^ other.t2_1 | _this__u8e3s4.s2_1 ^ other.s2_1) === 0;
  }
  function hashCode(l) {
    return l.s2_1 ^ l.t2_1;
  }
  function fromInt(value) {
    // Inline function 'kotlin.js.unsafeCast' call
    return new Long(value, value >> 31);
  }
  function ToStringTableEntry(w, d, mHat, paddingZeros) {
    this.y2_1 = w;
    this.z2_1 = d;
    this.a3_1 = mHat;
    this.b3_1 = paddingZeros;
  }
  function makeToStringTable() {
    // Inline function 'kotlin.arrayOfNulls' call
    var r = Array(37);
    var inductionVariable = 2;
    if (inductionVariable <= 36)
      do {
        var base = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var barrier = 1073741824 / base | 0;
        var d = base;
        var w = 1;
        var paddingZeros = '0';
        while (d <= barrier) {
          d = imul(d, base);
          w = w + 1 | 0;
          paddingZeros = paddingZeros + '0';
        }
        var mHat = 1.0 / d + 2.6469779601696886E-23;
        r[base] = new ToStringTableEntry(w, d, mHat, paddingZeros);
      }
       while (inductionVariable <= 36);
    return r;
  }
  function ulongToStringLarge(value, base) {
    var entry = ensureNotNull(ToStringTable[base]);
    var d = entry.z2_1;
    var aHat = ulongToDouble(value);
    // Inline function 'kotlin.math.floor' call
    var x = aHat * entry.a3_1;
    var qHat = Math.floor(x);
    var tmp = convertToInt(value);
    // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
    var tmp$ret$1 = qHat | 0;
    var rHat = tmp - imul(d, tmp$ret$1) | 0;
    if (rHat < 0) {
      qHat = qHat - 1.0;
      rHat = rHat + d | 0;
    }
    // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
    var qStr = qHat.toString(base);
    // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
    var rStr = rHat.toString(base);
    return qStr + substring(entry.b3_1, rStr.length) + rStr;
  }
  function negate(_this__u8e3s4) {
    var rlow = -_this__u8e3s4.s2_1 | 0;
    // Inline function 'kotlin.js.internal.boxedLong.boolToInt' call
    var rhigh = (-_this__u8e3s4.t2_1 | 0) - (!(rlow === 0) | 0) | 0;
    return new Long(rlow, rhigh);
  }
  function ulongToDouble(value) {
    var tmp0 = convertToInt(value);
    // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.uintToDouble' call
    return (convertToInt(shiftRightUnsigned(value, 32)) >>> 0) * 4.294967296E9 + (tmp0 >>> 0);
  }
  function ulongDivide(v1, v2) {
    // Inline function 'kotlin.ULong.toLong' call
    var a = ULong$__get_data__impl__cmi1vp(v1);
    // Inline function 'kotlin.ULong.toLong' call
    var b = ULong$__get_data__impl__cmi1vp(v2);
    var alo = convertToInt(a);
    var ahi = convertToInt(shiftRightUnsigned(a, 32));
    var blo = convertToInt(b);
    var bhi = convertToInt(shiftRightUnsigned(b, 32));
    // Inline function 'kotlin.js.internal.boxedLong.bothZero' call
    if ((bhi | blo & -2097152) === 0) {
      // Inline function 'kotlin.toUInt' call
      var tmp0 = UInt$__init__impl__unqkj9(ahi);
      // Inline function 'kotlin.toUInt' call
      // Inline function 'kotlin.UInt.div' call
      var other = UInt$__init__impl__unqkj9(blo);
      // Inline function 'kotlin.UInt.toInt' call
      var this_0 = uintDivide(tmp0, other);
      var quotHi = UInt$__get_data__impl__yvdep0(this_0);
      var k = ahi - imul(blo, quotHi) | 0;
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var quotLo = ((k >>> 0) * 4.294967296E9 + (alo >>> 0)) / blo | 0;
      // Inline function 'kotlin.js.internal.boxedLong.makeULong' call
      // Inline function 'kotlin.toUInt' call
      // Inline function 'kotlin.UInt.toULong' call
      var this_1 = UInt$__init__impl__unqkj9(quotLo);
      // Inline function 'kotlin.uintToULong' call
      // Inline function 'kotlin.uintToLong' call
      var value = UInt$__get_data__impl__yvdep0(this_1);
      var tmp$ret$15 = bitwiseAnd(fromInt(value), new Long(-1, 0));
      var tmp0_0 = ULong$__init__impl__fjierw(tmp$ret$15);
      // Inline function 'kotlin.toUInt' call
      // Inline function 'kotlin.UInt.toULong' call
      var this_2 = UInt$__init__impl__unqkj9(quotHi);
      // Inline function 'kotlin.uintToULong' call
      // Inline function 'kotlin.uintToLong' call
      var value_0 = UInt$__get_data__impl__yvdep0(this_2);
      var tmp$ret$19 = bitwiseAnd(fromInt(value_0), new Long(-1, 0));
      // Inline function 'kotlin.ULong.shl' call
      var this_3 = ULong$__init__impl__fjierw(tmp$ret$19);
      // Inline function 'kotlin.ULong.or' call
      var other_0 = ULong$__init__impl__fjierw(shiftLeft(ULong$__get_data__impl__cmi1vp(this_3), 32));
      return ULong$__init__impl__fjierw(bitwiseOr(ULong$__get_data__impl__cmi1vp(tmp0_0), ULong$__get_data__impl__cmi1vp(other_0)));
    } else {
      if (bhi >= 0) {
        // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
        // Inline function 'kotlin.uintToDouble' call
        // Inline function 'kotlin.uintToDouble' call
        var aHat = (ahi >>> 0) * 4.294967296E9 + (alo >>> 0);
        // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
        // Inline function 'kotlin.uintToDouble' call
        // Inline function 'kotlin.uintToDouble' call
        var bHat = (bhi >>> 0) * 4.294967296E9 + (blo >>> 0);
        // Inline function 'kotlin.ULong.toLong' call
        var this_4 = ulongFromUnsignedSafeDouble(aHat / bHat + 0.00390625);
        var qHat = ULong$__get_data__impl__cmi1vp(this_4);
        var rHat = subtract(a, multiply(b, qHat));
        var tmp;
        if (compare(rHat, new Long(0, 0)) < 0) {
          // Inline function 'kotlin.toULong' call
          var this_5 = subtract(qHat, new Long(1, 0));
          tmp = ULong$__init__impl__fjierw(this_5);
        } else {
          // Inline function 'kotlin.toULong' call
          tmp = ULong$__init__impl__fjierw(qHat);
        }
        return tmp;
      } else {
        // Inline function 'kotlin.ULong.compareTo' call
        if (ulongCompare(ULong$__get_data__impl__cmi1vp(v1), ULong$__get_data__impl__cmi1vp(v2)) >= 0) {
          return ULong$__init__impl__fjierw(new Long(1, 0));
        } else {
          return ULong$__init__impl__fjierw(new Long(0, 0));
        }
      }
    }
  }
  function ulongToString(value, base) {
    var low = convertToInt(value);
    var high = convertToInt(shiftRightUnsigned(value, 32));
    if (high === 0) {
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
      return (low >>> 0).toString(base);
    } else if ((high & -2097152) === 0) {
      // Inline function 'kotlin.js.internal.boxedLong.jsToString' call
      return ulongToDouble(value).toString(base);
    } else {
      return ulongToStringLarge(value, base);
    }
  }
  function ulongFromUnsignedSafeDouble(value) {
    // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
    var tmp0 = value | 0;
    // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
    // Inline function 'kotlin.js.internal.boxedLong.makeULong' call
    var high = value * 2.3283064365386963E-10 | 0;
    // Inline function 'kotlin.toUInt' call
    // Inline function 'kotlin.UInt.toULong' call
    var this_0 = UInt$__init__impl__unqkj9(tmp0);
    // Inline function 'kotlin.uintToULong' call
    // Inline function 'kotlin.uintToLong' call
    var value_0 = UInt$__get_data__impl__yvdep0(this_0);
    var tmp$ret$6 = bitwiseAnd(fromInt(value_0), new Long(-1, 0));
    var tmp0_0 = ULong$__init__impl__fjierw(tmp$ret$6);
    // Inline function 'kotlin.toUInt' call
    // Inline function 'kotlin.UInt.toULong' call
    var this_1 = UInt$__init__impl__unqkj9(high);
    // Inline function 'kotlin.uintToULong' call
    // Inline function 'kotlin.uintToLong' call
    var value_1 = UInt$__get_data__impl__yvdep0(this_1);
    var tmp$ret$10 = bitwiseAnd(fromInt(value_1), new Long(-1, 0));
    // Inline function 'kotlin.ULong.shl' call
    var this_2 = ULong$__init__impl__fjierw(tmp$ret$10);
    // Inline function 'kotlin.ULong.or' call
    var other = ULong$__init__impl__fjierw(shiftLeft(ULong$__get_data__impl__cmi1vp(this_2), 32));
    return ULong$__init__impl__fjierw(bitwiseOr(ULong$__get_data__impl__cmi1vp(tmp0_0), ULong$__get_data__impl__cmi1vp(other)));
  }
  function add(_this__u8e3s4, other) {
    var rlow = _this__u8e3s4.s2_1 + other.s2_1 | 0;
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.js.internal.boxedLong.boolToInt' call
    var rhigh = (_this__u8e3s4.t2_1 + other.t2_1 | 0) + (rlow >>> 0 < _this__u8e3s4.s2_1 >>> 0 | 0) | 0;
    return new Long(rlow, rhigh);
  }
  function subtract(_this__u8e3s4, other) {
    var rlow = _this__u8e3s4.s2_1 - other.s2_1 | 0;
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.js.internal.boxedLong.boolToInt' call
    var rhigh = (_this__u8e3s4.t2_1 - other.t2_1 | 0) - (rlow >>> 0 > _this__u8e3s4.s2_1 >>> 0 | 0) | 0;
    return new Long(rlow, rhigh);
  }
  function multiply(_this__u8e3s4, other) {
    var alow = _this__u8e3s4.s2_1;
    var blow = other.s2_1;
    var a0 = alow & 65535;
    var a1 = alow >>> 16 | 0;
    var b0 = blow & 65535;
    var b1 = blow >>> 16 | 0;
    var a0b0 = imul(a0, b0);
    var a1b0 = imul(a1, b0);
    var a0b1 = imul(a0, b1);
    var rlow = a0b0 + ((a1b0 + a0b1 | 0) << 16) | 0;
    var c1part = (a0b0 >>> 16 | 0) + a0b1 | 0;
    var rhigh = (((imul(alow, other.t2_1) + imul(_this__u8e3s4.t2_1, blow) | 0) + imul(a1, b1) | 0) + (c1part >>> 16 | 0) | 0) + (((c1part & 65535) + a1b0 | 0) >>> 16 | 0) | 0;
    return new Long(rlow, rhigh);
  }
  function divide(_this__u8e3s4, other) {
    var thisHigh = _this__u8e3s4.t2_1;
    var otherHigh = other.t2_1;
    var a = thisHigh < 0 ? negate(_this__u8e3s4) : _this__u8e3s4;
    var b = otherHigh < 0 ? negate(other) : other;
    var alo = a.s2_1;
    var ahi = a.t2_1;
    var blo = b.s2_1;
    var bhi = b.t2_1;
    var tmp;
    // Inline function 'kotlin.js.internal.boxedLong.bothZero' call
    if ((bhi | blo & -2097152) === 0) {
      // Inline function 'kotlin.toUInt' call
      var tmp0 = UInt$__init__impl__unqkj9(ahi);
      // Inline function 'kotlin.toUInt' call
      // Inline function 'kotlin.UInt.div' call
      var other_0 = UInt$__init__impl__unqkj9(blo);
      // Inline function 'kotlin.UInt.toInt' call
      var this_0 = uintDivide(tmp0, other_0);
      var quotHi = UInt$__get_data__impl__yvdep0(this_0);
      var k = ahi - imul(blo, quotHi) | 0;
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var quotLo = ((k >>> 0) * 4.294967296E9 + (alo >>> 0)) / blo | 0;
      tmp = new Long(quotLo, quotHi);
    } else {
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      var aHat = (ahi >>> 0) * 4.294967296E9 + (alo >>> 0);
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      var bHat = (bhi >>> 0) * 4.294967296E9 + (blo >>> 0);
      // Inline function 'kotlin.js.internal.boxedLong.fromUnsignedSafeDouble' call
      var x = aHat / bHat + 0.00390625;
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var tmp_0 = x | 0;
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var tmp$ret$17 = x * 2.3283064365386963E-10 | 0;
      var qHat = new Long(tmp_0, tmp$ret$17);
      var rHat = subtract(a, multiply(b, qHat));
      tmp = isNegative(rHat) ? subtract(qHat, new Long(1, 0)) : qHat;
    }
    var q = tmp;
    if ((thisHigh ^ otherHigh) < 0) {
      return negate(q);
    } else {
      return q;
    }
  }
  function isNegative(_this__u8e3s4) {
    return _this__u8e3s4.t2_1 < 0;
  }
  function modulo(_this__u8e3s4, other) {
    var thisHigh = _this__u8e3s4.t2_1;
    var otherHigh = other.t2_1;
    var a = thisHigh < 0 ? negate(_this__u8e3s4) : _this__u8e3s4;
    var b = otherHigh < 0 ? negate(other) : other;
    var alo = a.s2_1;
    var ahi = a.t2_1;
    var blo = b.s2_1;
    var bhi = b.t2_1;
    var tmp;
    // Inline function 'kotlin.js.internal.boxedLong.bothZero' call
    if ((bhi | blo & -2097152) === 0) {
      // Inline function 'kotlin.toUInt' call
      var tmp0 = UInt$__init__impl__unqkj9(ahi);
      // Inline function 'kotlin.toUInt' call
      // Inline function 'kotlin.UInt.rem' call
      var other_0 = UInt$__init__impl__unqkj9(blo);
      // Inline function 'kotlin.UInt.toInt' call
      var this_0 = uintRemainder(tmp0, other_0);
      var k = UInt$__get_data__impl__yvdep0(this_0);
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var quotLo = ((k >>> 0) * 4.294967296E9 + (alo >>> 0)) / blo | 0;
      var remLo = alo - imul(blo, quotLo) | 0;
      tmp = new Long(remLo, 0);
    } else {
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      var aHat = (ahi >>> 0) * 4.294967296E9 + (alo >>> 0);
      // Inline function 'kotlin.js.internal.boxedLong.toUnsignedNumber' call
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      var bHat = (bhi >>> 0) * 4.294967296E9 + (blo >>> 0);
      // Inline function 'kotlin.js.internal.boxedLong.fromUnsignedSafeDouble' call
      var x = aHat / bHat + 0.00390625;
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var tmp_0 = x | 0;
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var tmp$ret$17 = x * 2.3283064365386963E-10 | 0;
      var qHat = new Long(tmp_0, tmp$ret$17);
      var rHat = subtract(a, multiply(b, qHat));
      tmp = isNegative(rHat) ? add(rHat, b) : rHat;
    }
    var r = tmp;
    if (thisHigh < 0) {
      return negate(r);
    } else {
      return r;
    }
  }
  function bitwiseAnd(_this__u8e3s4, other) {
    return new Long(_this__u8e3s4.s2_1 & other.s2_1, _this__u8e3s4.t2_1 & other.t2_1);
  }
  function bitwiseOr(_this__u8e3s4, other) {
    return new Long(_this__u8e3s4.s2_1 | other.s2_1, _this__u8e3s4.t2_1 | other.t2_1);
  }
  function bitwiseXor(_this__u8e3s4, other) {
    return new Long(_this__u8e3s4.s2_1 ^ other.s2_1, _this__u8e3s4.t2_1 ^ other.t2_1);
  }
  function invert(_this__u8e3s4) {
    return new Long(~_this__u8e3s4.s2_1, ~_this__u8e3s4.t2_1);
  }
  function shiftLeft(_this__u8e3s4, numBits) {
    if ((numBits & 32) === 0) {
      return new Long(_this__u8e3s4.s2_1 << numBits, _this__u8e3s4.t2_1 << numBits | ((_this__u8e3s4.s2_1 >>> 1 | 0) >>> (31 - numBits | 0) | 0));
    } else {
      return new Long(0, _this__u8e3s4.s2_1 << numBits);
    }
  }
  function shiftRight(_this__u8e3s4, numBits) {
    if ((numBits & 32) === 0) {
      return new Long(_this__u8e3s4.s2_1 >>> numBits | 0 | _this__u8e3s4.t2_1 << 1 << (31 - numBits | 0), _this__u8e3s4.t2_1 >> numBits);
    } else {
      return new Long(_this__u8e3s4.t2_1 >> numBits, _this__u8e3s4.t2_1 >> 31);
    }
  }
  function shiftRightUnsigned(_this__u8e3s4, numBits) {
    if ((numBits & 32) === 0) {
      return new Long(_this__u8e3s4.s2_1 >>> numBits | 0 | _this__u8e3s4.t2_1 << 1 << (31 - numBits | 0), _this__u8e3s4.t2_1 >>> numBits | 0);
    } else {
      return new Long(_this__u8e3s4.t2_1 >>> numBits | 0, 0);
    }
  }
  function numberToLong(a) {
    var tmp;
    if (a instanceof Long) {
      tmp = a;
    } else {
      tmp = fromNumber(a);
    }
    return tmp;
  }
  function fromNumber(value) {
    if (value <= -9.223372036854776E18) {
      return MIN_VALUE;
    } else if (value >= 9.223372036854776E18) {
      return MAX_VALUE;
    } else {
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var rawLow = value | 0;
      // Inline function 'kotlin.js.internal.boxedLong.jsToInt32' call
      var rawHigh = value * 2.3283064365386963E-10 | 0;
      return new Long(rawLow, value < 0 && !(rawLow === 0) ? rawHigh - 1 | 0 : rawHigh);
    }
  }
  function isLongArray(a) {
    return isJsArray(a) && a.$type$ === 'LongArray';
  }
  function charSequenceGet(a, index) {
    var tmp;
    if (isString(a)) {
      tmp = charCodeAt(a, index);
    } else {
      tmp = a.b(index);
    }
    return tmp;
  }
  function isString(a) {
    return typeof a === 'string';
  }
  function charCodeAt(_this__u8e3s4, index) {
    // Inline function 'kotlin.js.asDynamic' call
    return _this__u8e3s4.charCodeAt(index);
  }
  function charSequenceLength(a) {
    var tmp;
    if (isString(a)) {
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.unsafeCast' call
      tmp = a.length;
    } else {
      tmp = a.a();
    }
    return tmp;
  }
  function charSequenceSubSequence(a, startIndex, endIndex) {
    var tmp;
    if (isString(a)) {
      tmp = substring_0(a, startIndex, endIndex);
    } else {
      tmp = a.c(startIndex, endIndex);
    }
    return tmp;
  }
  function arrayToString(array) {
    return joinToString(array, ', ', '[', ']', VOID, VOID, arrayToString$lambda);
  }
  function contentEqualsInternal(_this__u8e3s4, other) {
    // Inline function 'kotlin.js.asDynamic' call
    var a = _this__u8e3s4;
    // Inline function 'kotlin.js.asDynamic' call
    var b = other;
    if (a === b)
      return true;
    if (a == null || b == null || !isArrayish(b) || a.length != b.length)
      return false;
    var inductionVariable = 0;
    var last = a.length;
    if (inductionVariable < last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (!equals(a[i], b[i])) {
          return false;
        }
      }
       while (inductionVariable < last);
    return true;
  }
  function contentHashCodeInternal(_this__u8e3s4) {
    // Inline function 'kotlin.js.asDynamic' call
    var a = _this__u8e3s4;
    if (a == null)
      return 0;
    var result = 1;
    var inductionVariable = 0;
    var last = a.length;
    if (inductionVariable < last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        result = imul(result, 31) + hashCode_0(a[i]) | 0;
      }
       while (inductionVariable < last);
    return result;
  }
  function arrayToString$lambda(it) {
    return toString_1(it);
  }
  function compareTo(a, b) {
    switch (typeof a) {
      case 'number':
        var tmp;
        if (typeof b === 'number') {
          tmp = doubleCompareTo(a, b);
        } else {
          if (b instanceof Long) {
            tmp = doubleCompareTo(a, toNumber(b));
          } else {
            tmp = primitiveCompareTo(a, b);
          }
        }

        var tmp_0 = tmp;
        break;
      case 'string':
      case 'boolean':
      case 'bigint':
        tmp_0 = primitiveCompareTo(a, b);
        break;
      default:
        tmp_0 = compareToDoNotIntrinsicify(a, b);
        break;
    }
    return tmp_0;
  }
  function doubleCompareTo(a, b) {
    var tmp;
    if (a < b) {
      tmp = -1;
    } else if (a > b) {
      tmp = 1;
    } else if (a === b) {
      var tmp_0;
      if (a !== 0) {
        tmp_0 = 0;
      } else {
        // Inline function 'kotlin.js.asDynamic' call
        var ia = 1 / a;
        var tmp_1;
        // Inline function 'kotlin.js.asDynamic' call
        if (ia === 1 / b) {
          tmp_1 = 0;
        } else {
          if (ia < 0) {
            tmp_1 = -1;
          } else {
            tmp_1 = 1;
          }
        }
        tmp_0 = tmp_1;
      }
      tmp = tmp_0;
    } else if (a !== a) {
      tmp = b !== b ? 0 : 1;
    } else {
      tmp = -1;
    }
    return tmp;
  }
  function primitiveCompareTo(a, b) {
    return a < b ? -1 : a > b ? 1 : 0;
  }
  function compareToDoNotIntrinsicify(a, b) {
    return a.d(b);
  }
  function identityHashCode(obj) {
    return getObjectHashCode(obj);
  }
  function objectCreate(proto) {
    proto = proto === VOID ? null : proto;
    return Object.create(proto);
  }
  function defineProp(obj, name, getter, setter, enumerable) {
    return Object.defineProperty(obj, name, {configurable: true, get: getter, set: setter, enumerable: enumerable});
  }
  function getObjectHashCode(obj) {
    // Inline function 'kotlin.js.jsIn' call
    if (!('kotlinHashCodeValue$' in obj)) {
      var hash = calculateRandomHash();
      var descriptor = new Object();
      descriptor.value = hash;
      descriptor.enumerable = false;
      Object.defineProperty(obj, 'kotlinHashCodeValue$', descriptor);
    }
    // Inline function 'kotlin.js.unsafeCast' call
    return obj['kotlinHashCodeValue$'];
  }
  function calculateRandomHash() {
    // Inline function 'kotlin.js.jsBitwiseOr' call
    return Math.random() * 4.294967296E9 | 0;
  }
  function toString_1(o) {
    var tmp;
    if (o == null) {
      tmp = 'null';
    } else if (isArrayish(o)) {
      tmp = '[...]';
    } else if (!(typeof o.toString === 'function')) {
      tmp = anyToString(o);
    } else {
      // Inline function 'kotlin.js.unsafeCast' call
      tmp = o.toString();
    }
    return tmp;
  }
  function anyToString(o) {
    return Object.prototype.toString.call(o);
  }
  function equals(obj1, obj2) {
    if (obj1 == null) {
      return obj2 == null;
    }
    if (obj2 == null) {
      return false;
    }
    if (typeof obj1 === 'object' && typeof obj1.equals === 'function') {
      return obj1.equals(obj2);
    }
    if (obj1 !== obj1) {
      return obj2 !== obj2;
    }
    if (typeof obj1 === 'number' && typeof obj2 === 'number') {
      var tmp;
      if (obj1 === obj2) {
        var tmp_0;
        if (obj1 !== 0) {
          tmp_0 = true;
        } else {
          // Inline function 'kotlin.js.asDynamic' call
          // Inline function 'kotlin.js.asDynamic' call
          tmp_0 = 1 / obj1 === 1 / obj2;
        }
        tmp = tmp_0;
      } else {
        tmp = false;
      }
      return tmp;
    }
    if (isCallableReference(obj1) && isCallableReference(obj2)) {
      if (obj1 === obj2)
        return true;
      if (obj1.$id != obj2.$id)
        return false;
      if (obj1.$flags != obj2.$flags)
        return false;
      if (obj1.$arity != obj2.$arity)
        return false;
      if (obj1.$bound == null && obj2.$bound == null)
        return true;
      if (obj1.$bound === obj2.$bound)
        return true;
      if (!isJsArray(obj1.$bound) || !isJsArray(obj2.$bound))
        return false;
      // Inline function 'kotlin.js.unsafeCast' call
      var bound1 = obj1.$bound;
      // Inline function 'kotlin.js.unsafeCast' call
      var bound2 = obj2.$bound;
      return contentEqualsInternal(bound1, bound2);
    }
    return obj1 === obj2;
  }
  function hashCode_0(obj) {
    if (obj == null)
      return 0;
    var typeOf = typeof obj;
    switch (typeOf) {
      case 'object':
        var tmp = 'function' === typeof obj.hashCode ? obj.hashCode() : getObjectHashCode(obj);
        break;
      case 'function':
        tmp = isCallableReference(obj) ? getCallableReferenceHashCode(obj) : getObjectHashCode(obj);
        break;
      case 'number':
        tmp = getNumberHashCode(obj);
        break;
      case 'boolean':
        // Inline function 'kotlin.js.unsafeCast' call

        tmp = getBooleanHashCode(obj);
        break;
      case 'string':
        tmp = getStringHashCode(String(obj));
        break;
      case 'bigint':
        // Inline function 'kotlin.js.unsafeCast' call

        tmp = getBigIntHashCode(obj);
        break;
      case 'symbol':
        tmp = getSymbolHashCode(obj);
        break;
      default:
        tmp = function () {
          throw new Error('Unexpected typeof `' + typeOf + '`');
        }();
        break;
    }
    return tmp;
  }
  function getCallableReferenceHashCode(obj) {
    // Inline function 'kotlin.js.unsafeCast' call
    var hash = obj.$flags;
    hash = imul(31, hash) + hashCode_0(obj.$id) | 0;
    var tmp = imul(31, hash);
    var tmp0_elvis_lhs = obj.$arity;
    // Inline function 'kotlin.js.unsafeCast' call
    hash = tmp + (tmp0_elvis_lhs == null ? -1 : tmp0_elvis_lhs) | 0;
    var bound = obj.$bound;
    if (bound != null && isJsArray(bound)) {
      // Inline function 'kotlin.js.unsafeCast' call
      var boundArray = bound;
      hash = imul(31, hash) + contentHashCodeInternal(boundArray) | 0;
    }
    return hash;
  }
  function getBooleanHashCode(value) {
    return value ? 1231 : 1237;
  }
  function getStringHashCode(str) {
    var hash = 0;
    var length = str.length;
    var inductionVariable = 0;
    var last = length - 1 | 0;
    if (inductionVariable <= last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.js.asDynamic' call
        var code = str.charCodeAt(i);
        hash = imul(hash, 31) + code | 0;
      }
       while (!(i === last));
    return hash;
  }
  function getBigIntHashCode(value) {
    var shift32 = BigInt(32);
    var shift64 = BigInt(64);
    var mask = BigInt(4.294967295E9);
    var bigintZero = BigInt(0);
    var hashCode = 0;
    var bigNumber = value;
    var endValue = value < bigintZero ? BigInt(-1) : bigintZero;
    while (!(bigNumber === endValue)) {
      // Inline function 'kotlin.js.internal.and' call
      // Inline function 'kotlin.js.jsBitwiseAnd' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.internal.toNumber' call
      var this_0 = bigNumber & mask;
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      var low = Number(this_0);
      // Inline function 'kotlin.js.internal.shr' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.internal.and' call
      // Inline function 'kotlin.js.jsBitwiseAnd' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.internal.toNumber' call
      var this_1 = bigNumber >> shift32 & mask;
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      var high = Number(this_1);
      hashCode = hashCode ^ low ^ high;
      // Inline function 'kotlin.js.internal.shr' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      bigNumber = bigNumber >> shift64;
    }
    return hashCode;
  }
  function getSymbolHashCode(value) {
    var hashCodeMap = symbolIsSharable(value) ? getSymbolMap() : getSymbolWeakMap();
    var cachedHashCode = hashCodeMap.get(value);
    if (cachedHashCode !== VOID)
      return cachedHashCode;
    var hash = calculateRandomHash();
    hashCodeMap.set(value, hash);
    return hash;
  }
  function symbolIsSharable(symbol) {
    return Symbol.keyFor(symbol) != VOID;
  }
  function getSymbolMap() {
    if (symbolMap === VOID) {
      symbolMap = new Map();
    }
    return symbolMap;
  }
  function getSymbolWeakMap() {
    if (symbolWeakMap === VOID) {
      symbolWeakMap = new WeakMap();
    }
    return symbolWeakMap;
  }
  var symbolMap;
  var symbolWeakMap;
  function boxIntrinsic(x) {
    // Inline function 'kotlin.error' call
    var message = 'Should be lowered';
    throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
  }
  function unboxIntrinsic(x) {
    // Inline function 'kotlin.error' call
    var message = 'Should be lowered';
    throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
  }
  function captureStack(instance, constructorFunction) {
    if (Error.captureStackTrace != null) {
      Error.captureStackTrace(instance, constructorFunction);
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      instance.stack = (new Error()).stack;
    }
  }
  function protoOf(constructor) {
    return constructor.prototype;
  }
  function defineMessage(message, cause) {
    var tmp;
    if (isUndefined(message)) {
      var tmp_0;
      if (isUndefined(cause)) {
        tmp_0 = message;
      } else {
        var tmp1_elvis_lhs = cause == null ? null : cause.toString();
        tmp_0 = tmp1_elvis_lhs == null ? VOID : tmp1_elvis_lhs;
      }
      tmp = tmp_0;
    } else {
      tmp = message == null ? VOID : message;
    }
    return tmp;
  }
  function isUndefined(value) {
    return value === VOID;
  }
  function extendThrowable(this_, message, cause) {
    defineFieldOnInstance(this_, 'message', defineMessage(message, cause));
    defineFieldOnInstance(this_, 'cause', cause);
    defineFieldOnInstance(this_, 'name', Object.getPrototypeOf(this_).constructor.name);
  }
  function defineFieldOnInstance(this_, name, value) {
    Object.defineProperty(this_, name, {configurable: true, writable: true, value: value});
  }
  function noWhenBranchMatchedException() {
    throw NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$();
  }
  function THROW_NPE() {
    throw NullPointerException$NullPointerException_init_$Create$();
  }
  function THROW_CCE() {
    throw ClassCastException$ClassCastException_init_$Create$();
  }
  function ensureNotNull(v) {
    var tmp;
    if (v == null) {
      THROW_NPE();
    } else {
      tmp = v;
    }
    return tmp;
  }
  function jsGenerateInterfaceSymbol() {
    return generateInterfaceSymbolById();
  }
  function createMetadata(kind, name, defaultConstructor, associatedObjectKey, associatedObjects, suspendArity) {
    var undef = VOID;
    return {kind: kind, simpleName: name, associatedObjectKey: associatedObjectKey, associatedObjects: associatedObjects, suspendArity: suspendArity, $kClass$: undef, defaultConstructor: defaultConstructor};
  }
  function initMetadataForClass(ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
    var kind = 'class';
    initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects);
  }
  function initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
    if (!(parent == null)) {
      ctor.prototype = Object.create(parent.prototype);
      ctor.prototype.constructor = ctor;
    }
    var metadata = createMetadata(kind, name, defaultConstructor, associatedObjectKey, associatedObjects, suspendArity);
    ctor.$metadata$ = metadata;
    var prototype = ctor.prototype;
    if (!(interfaces == null)) {
      var inductionVariable = 0;
      var last = interfaces.length;
      while (inductionVariable < last) {
        var i = interfaces[inductionVariable];
        inductionVariable = inductionVariable + 1 | 0;
        Object.assign(prototype, i.prototype);
        prototype[i.Symbol] = true;
      }
    }
    if (kind === 'interface') {
      ctor.Symbol = generateInterfaceSymbolById();
    }
  }
  function generateInterfaceSymbolById() {
    return '#__interface_' + generateInterfaceId();
  }
  function generateInterfaceId() {
    if (globalInterfaceId === VOID) {
      globalInterfaceId = 0;
    }
    // Inline function 'kotlin.js.unsafeCast' call
    globalInterfaceId = globalInterfaceId + 1 | 0;
    return globalInterfaceId;
  }
  var globalInterfaceId;
  function initMetadataForObject(ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
    var kind = 'object';
    initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects);
  }
  function initMetadataForInterface(ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects) {
    var kind = 'interface';
    initMetadataFor(kind, ctor, name, defaultConstructor, parent, interfaces, suspendArity, associatedObjectKey, associatedObjects);
  }
  function initMetadataForLambda(ctor, parent, interfaces, suspendArity) {
    initMetadataForClass(ctor, 'Lambda', VOID, parent, interfaces, suspendArity);
  }
  function initMetadataForCoroutine(ctor, parent, interfaces, suspendArity) {
    initMetadataForClass(ctor, 'Coroutine', VOID, parent, interfaces, suspendArity);
  }
  function initMetadataForFunctionReference(ctor, parent, interfaces, suspendArity) {
    initMetadataForClass(ctor, 'FunctionReference', VOID, parent, interfaces, suspendArity);
  }
  function initMetadataForCompanion(ctor, parent, interfaces, suspendArity) {
    initMetadataForObject(ctor, 'Companion', VOID, parent, interfaces, suspendArity);
  }
  function toByte(a) {
    // Inline function 'kotlin.js.unsafeCast' call
    return a << 24 >> 24;
  }
  function numberToInt(a) {
    var tmp;
    if (a instanceof Long) {
      tmp = convertToInt(a);
    } else {
      tmp = doubleToInt(a);
    }
    return tmp;
  }
  function doubleToInt(a) {
    var tmp;
    if (a > 2147483647) {
      tmp = 2147483647;
    } else if (a < -2147483648) {
      tmp = -2147483648;
    } else {
      // Inline function 'kotlin.js.jsBitwiseOr' call
      tmp = a | 0;
    }
    return tmp;
  }
  function toShort(a) {
    // Inline function 'kotlin.js.unsafeCast' call
    return a << 16 >> 16;
  }
  function numberToChar(a) {
    // Inline function 'kotlin.toUShort' call
    var this_0 = numberToInt(a);
    var tmp$ret$0 = UShort$__init__impl__7pn4oy(toShort(this_0));
    return Char$__init__impl__fq95zl_0(tmp$ret$0);
  }
  var ByteCompanionObject$instance;
  function ByteCompanionObject() {
    this.MIN_VALUE = -128;
    this.MAX_VALUE = 127;
    this.SIZE_BYTES = 1;
    this.SIZE_BITS = 8;
  }
  protoOf(ByteCompanionObject).c3 = function () {
    return this.MIN_VALUE;
  };
  protoOf(ByteCompanionObject).d3 = function () {
    return this.MAX_VALUE;
  };
  protoOf(ByteCompanionObject).e3 = function () {
    return 1;
  };
  protoOf(ByteCompanionObject).f3 = function () {
    return 8;
  };
  var ShortCompanionObject$instance;
  function ShortCompanionObject() {
    this.MIN_VALUE = -32768;
    this.MAX_VALUE = 32767;
    this.SIZE_BYTES = 2;
    this.SIZE_BITS = 16;
  }
  protoOf(ShortCompanionObject).c3 = function () {
    return this.MIN_VALUE;
  };
  protoOf(ShortCompanionObject).d3 = function () {
    return this.MAX_VALUE;
  };
  protoOf(ShortCompanionObject).e3 = function () {
    return 2;
  };
  protoOf(ShortCompanionObject).f3 = function () {
    return 16;
  };
  var IntCompanionObject$instance;
  function IntCompanionObject() {
    this.MIN_VALUE = -2147483648;
    this.MAX_VALUE = 2147483647;
    this.SIZE_BYTES = 4;
    this.SIZE_BITS = 32;
  }
  protoOf(IntCompanionObject).c3 = function () {
    return this.MIN_VALUE;
  };
  protoOf(IntCompanionObject).d3 = function () {
    return this.MAX_VALUE;
  };
  protoOf(IntCompanionObject).e3 = function () {
    return 4;
  };
  protoOf(IntCompanionObject).f3 = function () {
    return 32;
  };
  var FloatCompanionObject$instance;
  function FloatCompanionObject() {
    this.MIN_VALUE = 1.4E-45;
    this.MAX_VALUE = 3.4028235E38;
    this.POSITIVE_INFINITY = Infinity;
    this.NEGATIVE_INFINITY = -Infinity;
    this.NaN = NaN;
    this.SIZE_BYTES = 4;
    this.SIZE_BITS = 32;
  }
  protoOf(FloatCompanionObject).c3 = function () {
    return 1.4E-45;
  };
  protoOf(FloatCompanionObject).d3 = function () {
    return 3.4028235E38;
  };
  protoOf(FloatCompanionObject).g3 = function () {
    return Infinity;
  };
  protoOf(FloatCompanionObject).h3 = function () {
    return -Infinity;
  };
  protoOf(FloatCompanionObject).i3 = function () {
    return NaN;
  };
  protoOf(FloatCompanionObject).e3 = function () {
    return 4;
  };
  protoOf(FloatCompanionObject).f3 = function () {
    return 32;
  };
  var DoubleCompanionObject$instance;
  function DoubleCompanionObject() {
    this.MIN_VALUE = 4.9E-324;
    this.MAX_VALUE = 1.7976931348623157E308;
    this.POSITIVE_INFINITY = Infinity;
    this.NEGATIVE_INFINITY = -Infinity;
    this.NaN = NaN;
    this.SIZE_BYTES = 8;
    this.SIZE_BITS = 64;
  }
  protoOf(DoubleCompanionObject).c3 = function () {
    return 4.9E-324;
  };
  protoOf(DoubleCompanionObject).d3 = function () {
    return 1.7976931348623157E308;
  };
  protoOf(DoubleCompanionObject).g3 = function () {
    return Infinity;
  };
  protoOf(DoubleCompanionObject).h3 = function () {
    return -Infinity;
  };
  protoOf(DoubleCompanionObject).i3 = function () {
    return NaN;
  };
  protoOf(DoubleCompanionObject).e3 = function () {
    return 8;
  };
  protoOf(DoubleCompanionObject).f3 = function () {
    return 64;
  };
  var StringCompanionObject$instance;
  function StringCompanionObject() {
  }
  var BooleanCompanionObject$instance;
  function BooleanCompanionObject() {
  }
  function numberRangeToNumber(start, endInclusive) {
    return new IntRange(start, endInclusive);
  }
  function get_propertyRefClassMetadataCache() {
    _init_properties_reflectRuntime_kt__5r4uu3();
    return propertyRefClassMetadataCache;
  }
  var propertyRefClassMetadataCache;
  function metadataObject() {
    _init_properties_reflectRuntime_kt__5r4uu3();
    return createMetadata('class');
  }
  function getPropertyCallableRef(name, paramCount, superType, getter, setter, linkageError) {
    _init_properties_reflectRuntime_kt__5r4uu3();
    getter.get = getter;
    getter.set = setter;
    getter.callableName = name;
    // Inline function 'kotlin.js.unsafeCast' call
    return getPropertyRefClass(getter, getKPropMetadata(paramCount, setter), superType);
  }
  function getPropertyRefClass(obj, metadata, superType) {
    _init_properties_reflectRuntime_kt__5r4uu3();
    obj.$metadata$ = metadata;
    obj.constructor = obj;
    var symbol = superType.Symbol;
    if (symbol != null) {
      // Inline function 'kotlin.js.asDynamic' call
      obj[symbol] = true;
    }
    Object.assign(obj, superType.prototype);
    return obj;
  }
  function getKPropMetadata(paramCount, setter) {
    _init_properties_reflectRuntime_kt__5r4uu3();
    return get_propertyRefClassMetadataCache()[paramCount][setter == null ? 0 : 1];
  }
  function constructCallableReference(callable, arity, flags, signatureId, name, bounds) {
    _init_properties_reflectRuntime_kt__5r4uu3();
    callable.callableName = name;
    callable.$flags = flags;
    callable.$arity = arity;
    callable.$id = signatureId;
    callable.$bound = bounds;
    return callable;
  }
  var properties_initialized_reflectRuntime_kt_inkhwd;
  function _init_properties_reflectRuntime_kt__5r4uu3() {
    var state = properties_initialized_reflectRuntime_kt_inkhwd;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_reflectRuntime_kt_inkhwd = 0;
    try {
      // Inline function 'kotlin.arrayOf' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.arrayOf' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.arrayOf' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.arrayOf' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      propertyRefClassMetadataCache = [[metadataObject(), metadataObject()], [metadataObject(), metadataObject()], [metadataObject(), metadataObject()]];
    } catch ($p) {
      var reason = $p;
      properties_initialized_reflectRuntime_kt_inkhwd = 2;
      staticInitializationFailure(reason);
    }
  }
  function staticInitializationFailureWithClassName(ctor) {
    var tmp1_safe_receiver = ctor == null ? null : ctor.$metadata$;
    staticInitializationFailure(null, tmp1_safe_receiver == null ? null : tmp1_safe_receiver.simpleName);
  }
  function isArrayish(o) {
    return isJsArray(o) || isView(o);
  }
  function isJsArray(obj) {
    // Inline function 'kotlin.js.unsafeCast' call
    return Array.isArray(obj);
  }
  function isCallableReference(value) {
    return typeof value === 'function' && value.$flags != null && value.$arity != null;
  }
  function isInterface(obj, iface) {
    return obj[iface.Symbol] === true;
  }
  function isArray(obj) {
    var tmp;
    if (isJsArray(obj)) {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = !obj.$type$;
    } else {
      tmp = false;
    }
    return tmp;
  }
  function isSuspendFunction(obj, arity) {
    var objTypeOf = typeof obj;
    if (objTypeOf === 'function') {
      // Inline function 'kotlin.js.unsafeCast' call
      return obj.$arity === arity;
    }
    // Inline function 'kotlin.js.unsafeCast' call
    var tmp1_safe_receiver = obj == null ? null : obj.constructor;
    var tmp2_safe_receiver = tmp1_safe_receiver == null ? null : tmp1_safe_receiver.$metadata$;
    var tmp3_elvis_lhs = tmp2_safe_receiver == null ? null : tmp2_safe_receiver.suspendArity;
    var tmp;
    if (tmp3_elvis_lhs == null) {
      return false;
    } else {
      tmp = tmp3_elvis_lhs;
    }
    var suspendArity = tmp;
    var result = false;
    var inductionVariable = 0;
    var last = suspendArity.length;
    $l$loop: while (inductionVariable < last) {
      var item = suspendArity[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      if (arity === item) {
        result = true;
        break $l$loop;
      }
    }
    return result;
  }
  function isNumber(a) {
    var tmp;
    if (typeof a === 'number') {
      tmp = true;
    } else {
      tmp = a instanceof Long;
    }
    return tmp;
  }
  function isComparable(value) {
    var type = typeof value;
    return type === 'string' || type === 'boolean' || isNumber(value) || isInterface(value, Comparable);
  }
  function isCharSequence(value) {
    return typeof value === 'string' || isInterface(value, CharSequence);
  }
  function isBooleanArray(a) {
    return isJsArray(a) && a.$type$ === 'BooleanArray';
  }
  function isByteArray(a) {
    // Inline function 'kotlin.js.jsInstanceOf' call
    return a instanceof Int8Array;
  }
  function isShortArray(a) {
    // Inline function 'kotlin.js.jsInstanceOf' call
    return a instanceof Int16Array;
  }
  function isCharArray(a) {
    var tmp;
    // Inline function 'kotlin.js.jsInstanceOf' call
    if (a instanceof Uint16Array) {
      tmp = a.$type$ === 'CharArray';
    } else {
      tmp = false;
    }
    return tmp;
  }
  function isIntArray(a) {
    // Inline function 'kotlin.js.jsInstanceOf' call
    return a instanceof Int32Array;
  }
  function isFloatArray(a) {
    // Inline function 'kotlin.js.jsInstanceOf' call
    return a instanceof Float32Array;
  }
  function isDoubleArray(a) {
    // Inline function 'kotlin.js.jsInstanceOf' call
    return a instanceof Float64Array;
  }
  function jsIsType(obj, jsClass) {
    if (jsClass === Object) {
      return obj != null;
    }
    var objType = typeof obj;
    var jsClassType = typeof jsClass;
    if (obj == null || jsClass == null || (!(objType === 'object') && !(objType === 'function'))) {
      return false;
    }
    var constructor = jsClassType === 'object' ? jsGetPrototypeOf(jsClass) : jsClass;
    var klassMetadata = constructor.$metadata$;
    if ((klassMetadata == null ? null : klassMetadata.kind) === 'interface') {
      return isInterface(obj, constructor);
    }
    // Inline function 'kotlin.js.jsInstanceOf' call
    return obj instanceof constructor;
  }
  function jsGetPrototypeOf(jsClass) {
    return Object.getPrototypeOf(jsClass);
  }
  var VOID;
  function copyOf(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, new Int32Array(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = new Int32Array(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    return tmp;
  }
  function copyOf_0(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    return arrayCopyResize(_this__u8e3s4, newSize, null);
  }
  function contentEquals(_this__u8e3s4, other) {
    return contentEqualsInternal(_this__u8e3s4, other);
  }
  function contentHashCode(_this__u8e3s4) {
    return contentHashCodeInternal(_this__u8e3s4);
  }
  function asList(_this__u8e3s4) {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return new ArrayList(_this__u8e3s4);
  }
  function copyOf_1(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, charArray(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = charArray(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    var copy = tmp;
    // Inline function 'withType' call
    copy.$type$ = 'CharArray';
    return copy;
  }
  function copyOf_2(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, new Float64Array(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = new Float64Array(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    return tmp;
  }
  function copyOf_3(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, new Float32Array(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = new Float32Array(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    return tmp;
  }
  function copyOf_4(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    if (!false)
      return fillFrom(_this__u8e3s4, longArray(newSize));
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, longArray(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = longArray(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    return tmp;
  }
  function copyOf_5(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, new Int16Array(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = new Int16Array(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    return tmp;
  }
  function copyOf_6(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var size = _this__u8e3s4.length;
    var tmp;
    if (newSize < 16 || size < 16) {
      tmp = fillFrom(_this__u8e3s4, new Int8Array(newSize));
    } else if (newSize > size) {
      // Inline function 'kotlin.also' call
      var this_0 = new Int8Array(newSize);
      // Inline function 'kotlin.js.asDynamic' call
      this_0.set(_this__u8e3s4);
      tmp = this_0;
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.slice(0, newSize);
    }
    return tmp;
  }
  function copyOf_7(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.require' call
    if (!(newSize >= 0)) {
      var message = 'Invalid new array size: ' + newSize + '.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var tmp0 = 'BooleanArray';
    // Inline function 'withType' call
    var array = arrayCopyResize(_this__u8e3s4, newSize, false);
    array.$type$ = tmp0;
    return array;
  }
  function sortWith(_this__u8e3s4, comparator) {
    if (_this__u8e3s4.length > 1) {
      sortArrayWith(_this__u8e3s4, comparator);
    }
  }
  function contentToString(_this__u8e3s4) {
    var tmp1_elvis_lhs = _this__u8e3s4 == null ? null : joinToString(_this__u8e3s4, ', ', '[', ']');
    return tmp1_elvis_lhs == null ? 'null' : tmp1_elvis_lhs;
  }
  function digitToIntImpl(code) {
    var index = binarySearchRange(Digit$getInstance().j3_1, code);
    var diff = code - Digit$getInstance().j3_1[index] | 0;
    return diff < 10 ? diff : -1;
  }
  function binarySearchRange(array, needle) {
    var bottom = 0;
    var top = array.length - 1 | 0;
    var middle = -1;
    var value = 0;
    while (bottom <= top) {
      middle = (bottom + top | 0) / 2 | 0;
      value = array[middle];
      if (needle > value)
        bottom = middle + 1 | 0;
      else if (needle === value)
        return middle;
      else
        top = middle - 1 | 0;
    }
    return middle - (needle < value ? 1 : 0) | 0;
  }
  var Digit$instance;
  function Digit$getInstance() {
    if (Digit$instance == null)
      new Digit();
    return Digit$instance;
  }
  function Digit() {
    Digit$instance = this;
    // Inline function 'kotlin.intArrayOf' call
    this.j3_1 = new Int32Array([48, 1632, 1776, 1984, 2406, 2534, 2662, 2790, 2918, 3046, 3174, 3302, 3430, 3558, 3664, 3792, 3872, 4160, 4240, 6112, 6160, 6470, 6608, 6784, 6800, 6992, 7088, 7232, 7248, 42528, 43216, 43264, 43472, 43504, 43600, 44016, 65296, 66720, 68912, 69734, 69872, 69942, 70096, 70384, 70736, 70864, 71248, 71360, 71472, 71904, 72016, 72784, 73040, 73120, 92768, 93008, 120782, 120792, 120802, 120812, 120822, 123200, 123632, 125264, 130032]);
  }
  function isWhitespaceImpl(code) {
    return (9 <= code ? code <= 13 : false) || (28 <= code ? code <= 32 : false) || code === 160 || (code > 4096 && (code === 5760 || (8192 <= code ? code <= 8202 : false) || code === 8232 || code === 8233 || code === 8239 || code === 8287 || code === 12288));
  }
  function Comparator() {
  }
  function eachCount(_this__u8e3s4) {
    // Inline function 'kotlin.collections.fold' call
    // Inline function 'kotlin.collections.aggregate' call
    // Inline function 'kotlin.collections.mutableMapOf' call
    // Inline function 'kotlin.collections.aggregateTo' call
    var destination = LinkedHashMap$LinkedHashMap_init_$Create$();
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s = _this__u8e3s4.k3();
    while (_iterator__ex2g4s.u()) {
      var e = _iterator__ex2g4s.v();
      var key = _this__u8e3s4.l3(e);
      var accumulator = destination.d2(key);
      // Inline function 'kotlin.collections.set' call
      var value = (accumulator == null && !destination.b2(key) ? 0 : accumulator) + 1 | 0;
      destination.j2(key, value);
    }
    return destination;
  }
  function isFinite(_this__u8e3s4) {
    return Number.isFinite(_this__u8e3s4);
  }
  function takeHighestOneBit(_this__u8e3s4) {
    var tmp;
    if (_this__u8e3s4 === 0) {
      tmp = 0;
    } else {
      // Inline function 'kotlin.countLeadingZeroBits' call
      tmp = 1 << (31 - clz32(_this__u8e3s4) | 0);
    }
    return tmp;
  }
  function isNaN_0(_this__u8e3s4) {
    return Number.isNaN(_this__u8e3s4);
  }
  function countLeadingZeroBits(_this__u8e3s4) {
    var high = _this__u8e3s4.t2_1;
    var tmp;
    if (high === 0) {
      // Inline function 'kotlin.countLeadingZeroBits' call
      var this_0 = _this__u8e3s4.s2_1;
      tmp = 32 + clz32(this_0) | 0;
    } else {
      // Inline function 'kotlin.countLeadingZeroBits' call
      tmp = clz32(high);
    }
    return tmp;
  }
  function isFinite_0(_this__u8e3s4) {
    return Number.isFinite(_this__u8e3s4);
  }
  function countTrailingZeroBits(_this__u8e3s4) {
    var low = _this__u8e3s4.s2_1;
    return low === 0 ? 32 + countTrailingZeroBits_0(_this__u8e3s4.t2_1) | 0 : countTrailingZeroBits_0(low);
  }
  function countTrailingZeroBits_0(_this__u8e3s4) {
    // Inline function 'kotlin.countLeadingZeroBits' call
    var this_0 = ~(_this__u8e3s4 | (-_this__u8e3s4 | 0));
    return 32 - clz32(this_0) | 0;
  }
  var Unit$instance;
  function Unit() {
  }
  protoOf(Unit).toString = function () {
    return 'kotlin.Unit';
  };
  function uintCompare(v1, v2) {
    var tmp;
    if (v1 === v2) {
      tmp = 0;
    } else {
      // Inline function 'kotlin.uintToDouble' call
      // Inline function 'kotlin.uintToDouble' call
      if (v1 >>> 0 < v2 >>> 0) {
        tmp = -1;
      } else {
        tmp = 1;
      }
    }
    return tmp;
  }
  function ulongCompare(v1, v2) {
    return bitwiseXor(v1, new Long(0, -2147483648)).u2(bitwiseXor(v2, new Long(0, -2147483648)));
  }
  function uintDivide(v1, v2) {
    // Inline function 'kotlin.UInt.toInt' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var d1 = UInt$__get_data__impl__yvdep0(v1) >>> 0;
    // Inline function 'kotlin.UInt.toInt' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var d2 = UInt$__get_data__impl__yvdep0(v2) >>> 0;
    // Inline function 'kotlin.toUInt' call
    var this_0 = d1 / d2 | 0;
    return UInt$__init__impl__unqkj9(this_0);
  }
  function uintRemainder(v1, v2) {
    // Inline function 'kotlin.UInt.toInt' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var d1 = UInt$__get_data__impl__yvdep0(v1) >>> 0;
    // Inline function 'kotlin.UInt.toInt' call
    // Inline function 'kotlin.uintToDouble' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var d2 = UInt$__get_data__impl__yvdep0(v2) >>> 0;
    // Inline function 'kotlin.toUInt' call
    var this_0 = d1 % d2 | 0;
    return UInt$__init__impl__unqkj9(this_0);
  }
  function copyToArray(collection) {
    var tmp;
    // Inline function 'kotlin.js.asDynamic' call
    if (collection.toArray !== undefined) {
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.unsafeCast' call
      tmp = collection.toArray();
    } else {
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      tmp = collectionToArray(collection);
    }
    return tmp;
  }
  function checkIndexOverflow(index) {
    if (index < 0) {
      throwIndexOverflow();
    }
    return index;
  }
  function arrayCopy(source, destination, destinationOffset, startIndex, endIndex) {
    AbstractList$Companion$instance.n3(startIndex, endIndex, source.length);
    var rangeSize = endIndex - startIndex | 0;
    AbstractList$Companion$instance.n3(destinationOffset, destinationOffset + rangeSize | 0, destination.length);
    if (isView(destination) && isView(source)) {
      // Inline function 'kotlin.js.asDynamic' call
      var subrange = source.subarray(startIndex, endIndex);
      // Inline function 'kotlin.js.asDynamic' call
      destination.set(subrange, destinationOffset);
    } else {
      if (!(source === destination) || destinationOffset <= startIndex) {
        var inductionVariable = 0;
        if (inductionVariable < rangeSize)
          do {
            var index = inductionVariable;
            inductionVariable = inductionVariable + 1 | 0;
            destination[destinationOffset + index | 0] = source[startIndex + index | 0];
          }
           while (inductionVariable < rangeSize);
      } else {
        var inductionVariable_0 = rangeSize - 1 | 0;
        if (0 <= inductionVariable_0)
          do {
            var index_0 = inductionVariable_0;
            inductionVariable_0 = inductionVariable_0 + -1 | 0;
            destination[destinationOffset + index_0 | 0] = source[startIndex + index_0 | 0];
          }
           while (0 <= inductionVariable_0);
      }
    }
  }
  function collectionToArray(collection) {
    return collectionToArrayCommonImpl(collection);
  }
  function listOf(element) {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var tmp$ret$0 = [element];
    return new ArrayList(tmp$ret$0);
  }
  function mapCapacity(expectedSize) {
    return expectedSize;
  }
  function checkCountOverflow(count) {
    if (count < 0) {
      throwCountOverflow();
    }
    return count;
  }
  function mapOf(pair) {
    return hashMapOf([pair]);
  }
  function setOf(element) {
    return hashSetOf([element]);
  }
  function sortWith_0(_this__u8e3s4, comparator) {
    collectionsSort(_this__u8e3s4, comparator);
  }
  function collectionsSort(list, comparator) {
    if (list.z() <= 1)
      return Unit$instance;
    var array = copyToArray(list);
    sortArrayWith(array, comparator);
    var inductionVariable = 0;
    var last = array.length;
    if (inductionVariable < last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        list.h2(i, array[i]);
      }
       while (inductionVariable < last);
  }
  function AbstractMutableCollection() {
    AbstractCollection.call(this);
  }
  protoOf(AbstractMutableCollection).e1 = function (elements) {
    this.o3();
    var modified = false;
    var _iterator__ex2g4s = elements.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      if (this.y(element))
        modified = true;
    }
    return modified;
  };
  protoOf(AbstractMutableCollection).toJSON = function () {
    return this.toArray();
  };
  protoOf(AbstractMutableCollection).o3 = function () {
  };
  function AbstractMutableList$IteratorImpl($outer) {
    this.r3_1 = $outer;
    this.p3_1 = 0;
    this.q3_1 = -1;
  }
  protoOf(AbstractMutableList$IteratorImpl).u = function () {
    return this.p3_1 < this.r3_1.z();
  };
  protoOf(AbstractMutableList$IteratorImpl).v = function () {
    if (!this.u())
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.p3_1;
    this.p3_1 = _unary__edvuaz + 1 | 0;
    this.q3_1 = _unary__edvuaz;
    return this.r3_1.a1(this.q3_1);
  };
  function AbstractMutableList() {
    AbstractMutableCollection.call(this);
    this.s3_1 = 0;
  }
  protoOf(AbstractMutableList).y = function (element) {
    this.o3();
    this.t3(this.z(), element);
    return true;
  };
  protoOf(AbstractMutableList).t = function () {
    return new AbstractMutableList$IteratorImpl(this);
  };
  protoOf(AbstractMutableList).x1 = function (element) {
    return this.u3(element) >= 0;
  };
  protoOf(AbstractMutableList).u3 = function (element) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlin.collections.indexOfFirst' call
      var index = 0;
      var _iterator__ex2g4s = this.t();
      while (_iterator__ex2g4s.u()) {
        var item = _iterator__ex2g4s.v();
        if (equals(item, element)) {
          tmp$ret$0 = index;
          break $l$block;
        }
        index = index + 1 | 0;
      }
      tmp$ret$0 = -1;
    }
    return tmp$ret$0;
  };
  protoOf(AbstractMutableList).equals = function (other) {
    if (other === this)
      return true;
    if (!(!(other == null) && isInterface(other, KtList)))
      return false;
    return AbstractList$Companion$instance.v3(this, other);
  };
  protoOf(AbstractMutableList).hashCode = function () {
    return AbstractList$Companion$instance.w3(this);
  };
  function AbstractMutableMap() {
    AbstractMap.call(this);
    this.z3_1 = null;
    this.a4_1 = null;
  }
  protoOf(AbstractMutableMap).b4 = function () {
    return new HashMapKeysDefault(this);
  };
  protoOf(AbstractMutableMap).c4 = function () {
    return new HashMapValuesDefault(this);
  };
  protoOf(AbstractMutableMap).e2 = function () {
    var tmp0_elvis_lhs = this.z3_1;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      // Inline function 'kotlin.also' call
      var this_0 = this.b4();
      this.z3_1 = this_0;
      tmp = this_0;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  };
  protoOf(AbstractMutableMap).f2 = function () {
    var tmp0_elvis_lhs = this.a4_1;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      // Inline function 'kotlin.also' call
      var this_0 = this.c4();
      this.a4_1 = this_0;
      tmp = this_0;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  };
  protoOf(AbstractMutableMap).o3 = function () {
  };
  function AbstractMutableSet() {
    AbstractMutableCollection.call(this);
  }
  protoOf(AbstractMutableSet).equals = function (other) {
    if (other === this)
      return true;
    if (!(!(other == null) && isInterface(other, KtSet)))
      return false;
    return AbstractSet$Companion$instance.g4(this, other);
  };
  protoOf(AbstractMutableSet).hashCode = function () {
    return AbstractSet$Companion$instance.h4(this);
  };
  function arrayOfUninitializedElements(capacity) {
    // Inline function 'kotlin.require' call
    if (!(capacity >= 0)) {
      var message = 'capacity must be non-negative.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    // Inline function 'kotlin.arrayOfNulls' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return Array(capacity);
  }
  function resetRange(_this__u8e3s4, fromIndex, toIndex) {
    // Inline function 'kotlin.js.nativeFill' call
    // Inline function 'kotlin.js.asDynamic' call
    _this__u8e3s4.fill(null, fromIndex, toIndex);
  }
  function copyOfUninitializedElements(_this__u8e3s4, newSize) {
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return copyOf_0(_this__u8e3s4, newSize);
  }
  var ArrayList$Companion$instance;
  function ArrayList$Companion$getInstance() {
    ArrayList$static_init();
    return ArrayList$Companion$instance;
  }
  var ArrayList$static_init_state;
  function ArrayList$static_init() {
    var state = ArrayList$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ArrayList);
    }
    ArrayList$static_init_state = 0;
    try {
      if (ArrayList$Companion$instance == null)
        new ArrayList$Companion();
    } catch ($p) {
      var reason = $p;
      ArrayList$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ArrayList$Companion() {
    ArrayList$Companion$instance = this;
    // Inline function 'kotlin.also' call
    var this_0 = ArrayList$ArrayList_init_$Create$_0(0);
    this_0.d1_1 = true;
    this.i4_1 = this_0;
  }
  function ArrayList$ArrayList_init_$Init$($this) {
    ArrayList$static_init();
    // Inline function 'kotlin.emptyArray' call
    var tmp$ret$0 = [];
    ArrayList.call($this, tmp$ret$0);
    return $this;
  }
  function ArrayList$ArrayList_init_$Create$() {
    return ArrayList$ArrayList_init_$Init$(objectCreate(protoOf(ArrayList)));
  }
  function ArrayList$ArrayList_init_$Init$_0(initialCapacity, $this) {
    ArrayList$static_init();
    // Inline function 'kotlin.emptyArray' call
    var tmp$ret$0 = [];
    ArrayList.call($this, tmp$ret$0);
    // Inline function 'kotlin.require' call
    if (!(initialCapacity >= 0)) {
      var message = 'Negative initial capacity: ' + initialCapacity;
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    return $this;
  }
  function ArrayList$ArrayList_init_$Create$_0(initialCapacity) {
    return ArrayList$ArrayList_init_$Init$_0(initialCapacity, objectCreate(protoOf(ArrayList)));
  }
  function ArrayList$ArrayList_init_$Init$_1(elements, $this) {
    ArrayList$static_init();
    // Inline function 'kotlin.collections.toTypedArray' call
    var tmp$ret$0 = copyToArray(elements);
    ArrayList.call($this, tmp$ret$0);
    return $this;
  }
  function ArrayList$ArrayList_init_$Create$_1(elements) {
    return ArrayList$ArrayList_init_$Init$_1(elements, objectCreate(protoOf(ArrayList)));
  }
  function ArrayList$increaseLength($this, amount) {
    var previous = $this.z();
    // Inline function 'kotlin.js.asDynamic' call
    $this.c1_1.length = $this.z() + amount | 0;
    return previous;
  }
  function ArrayList$rangeCheck($this, index) {
    // Inline function 'kotlin.apply' call
    AbstractList$Companion$instance.j4(index, $this.z());
    return index;
  }
  function ArrayList$insertionRangeCheck($this, index) {
    // Inline function 'kotlin.apply' call
    AbstractList$Companion$instance.k4(index, $this.z());
    return index;
  }
  function ArrayList(array) {
    ArrayList$Companion$getInstance();
    ArrayList$static_init();
    AbstractMutableList.call(this);
    this.c1_1 = array;
    this.d1_1 = false;
  }
  protoOf(ArrayList).l4 = function () {
    this.o3();
    this.d1_1 = true;
    return this.z() > 0 ? this : ArrayList$Companion$getInstance().i4_1;
  };
  protoOf(ArrayList).m4 = function (minCapacity) {
  };
  protoOf(ArrayList).z = function () {
    return this.c1_1.length;
  };
  protoOf(ArrayList).a1 = function (index) {
    return this.c1_1[ArrayList$rangeCheck(this, index)];
  };
  protoOf(ArrayList).h2 = function (index, element) {
    this.o3();
    ArrayList$rangeCheck(this, index);
    // Inline function 'kotlin.apply' call
    var this_0 = this.c1_1[index];
    this.c1_1[index] = element;
    return this_0;
  };
  protoOf(ArrayList).y = function (element) {
    this.o3();
    // Inline function 'kotlin.js.asDynamic' call
    this.c1_1.push(element);
    this.s3_1 = this.s3_1 + 1 | 0;
    return true;
  };
  protoOf(ArrayList).t3 = function (index, element) {
    this.o3();
    // Inline function 'kotlin.js.asDynamic' call
    this.c1_1.splice(ArrayList$insertionRangeCheck(this, index), 0, element);
    this.s3_1 = this.s3_1 + 1 | 0;
  };
  protoOf(ArrayList).e1 = function (elements) {
    this.o3();
    if (elements.r())
      return false;
    var offset = ArrayList$increaseLength(this, elements.z());
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s = elements.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var index_0 = checkIndexOverflow(_unary__edvuaz);
      this.c1_1[offset + index_0 | 0] = item;
    }
    this.s3_1 = this.s3_1 + 1 | 0;
    return true;
  };
  protoOf(ArrayList).i2 = function (index) {
    this.o3();
    ArrayList$rangeCheck(this, index);
    this.s3_1 = this.s3_1 + 1 | 0;
    var tmp;
    if (index === get_lastIndex_2(this)) {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = this.c1_1.pop();
    } else {
      // Inline function 'kotlin.js.asDynamic' call
      tmp = this.c1_1.splice(index, 1)[0];
    }
    return tmp;
  };
  protoOf(ArrayList).u3 = function (element) {
    return indexOf(this.c1_1, element);
  };
  protoOf(ArrayList).toString = function () {
    return arrayToString(this.c1_1);
  };
  protoOf(ArrayList).n4 = function () {
    return [].slice.call(this.c1_1);
  };
  protoOf(ArrayList).toArray = function () {
    return this.n4();
  };
  protoOf(ArrayList).o3 = function () {
    if (this.d1_1)
      throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  var _stableSortingIsSupported;
  function sortArrayWith(array, comparator) {
    if (getStableSortingIsSupported()) {
      var comparison = sortArrayWith$lambda(comparator);
      // Inline function 'kotlin.js.asDynamic' call
      array.sort(comparison);
    } else {
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      mergeSort(array, 0, get_lastIndex(array), comparator);
    }
  }
  function getStableSortingIsSupported() {
    var tmp0_safe_receiver = _stableSortingIsSupported;
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp0_safe_receiver;
    }
    _stableSortingIsSupported = false;
    // Inline function 'kotlin.js.unsafeCast' call
    var array = [];
    var inductionVariable = 0;
    if (inductionVariable < 600)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.js.asDynamic' call
        array.push(index);
      }
       while (inductionVariable < 600);
    var comparison = getStableSortingIsSupported$lambda;
    // Inline function 'kotlin.js.asDynamic' call
    array.sort(comparison);
    var inductionVariable_0 = 1;
    var last = array.length;
    if (inductionVariable_0 < last)
      do {
        var index_0 = inductionVariable_0;
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        var a = array[index_0 - 1 | 0];
        var b = array[index_0];
        if ((a & 3) === (b & 3) && a >= b)
          return false;
      }
       while (inductionVariable_0 < last);
    _stableSortingIsSupported = true;
    return true;
  }
  function mergeSort(array, start, endInclusive, comparator) {
    // Inline function 'kotlin.arrayOfNulls' call
    var size = array.length;
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var buffer = Array(size);
    var result = mergeSort_0(array, buffer, start, endInclusive, comparator);
    if (!(result === array)) {
      var inductionVariable = start;
      if (inductionVariable <= endInclusive)
        do {
          var i = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          array[i] = result[i];
        }
         while (!(i === endInclusive));
    }
  }
  function mergeSort_0(array, buffer, start, end, comparator) {
    if (start === end) {
      return array;
    }
    var median = (start + end | 0) / 2 | 0;
    var left = mergeSort_0(array, buffer, start, median, comparator);
    var right = mergeSort_0(array, buffer, median + 1 | 0, end, comparator);
    var target = left === buffer ? array : buffer;
    var leftIndex = start;
    var rightIndex = median + 1 | 0;
    var inductionVariable = start;
    if (inductionVariable <= end)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (leftIndex <= median && rightIndex <= end) {
          var leftValue = left[leftIndex];
          var rightValue = right[rightIndex];
          if (comparator.compare(leftValue, rightValue) <= 0) {
            target[i] = leftValue;
            leftIndex = leftIndex + 1 | 0;
          } else {
            target[i] = rightValue;
            rightIndex = rightIndex + 1 | 0;
          }
        } else if (leftIndex <= median) {
          target[i] = left[leftIndex];
          leftIndex = leftIndex + 1 | 0;
        } else {
          target[i] = right[rightIndex];
          rightIndex = rightIndex + 1 | 0;
        }
      }
       while (!(i === end));
    return target;
  }
  function sortArrayWith$lambda($comparator) {
    return function (a, b) {
      return $comparator.compare(a, b);
    };
  }
  function getStableSortingIsSupported$lambda(a, b) {
    return (a & 3) - (b & 3) | 0;
  }
  function HashMap$HashMap_init_$Init$(internalMap, $this) {
    AbstractMutableMap.call($this);
    HashMap.call($this);
    $this.s4_1 = internalMap;
    return $this;
  }
  function HashMap$HashMap_init_$Init$_0($this) {
    HashMap$HashMap_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$(), $this);
    return $this;
  }
  function HashMap$HashMap_init_$Create$() {
    return HashMap$HashMap_init_$Init$_0(objectCreate(protoOf(HashMap)));
  }
  function HashMap$HashMap_init_$Init$_1(initialCapacity, loadFactor, $this) {
    HashMap$HashMap_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_2(initialCapacity, loadFactor), $this);
    return $this;
  }
  function HashMap$HashMap_init_$Init$_2(initialCapacity, $this) {
    HashMap$HashMap_init_$Init$_1(initialCapacity, 1.0, $this);
    return $this;
  }
  function HashMap$HashMap_init_$Create$_0(initialCapacity) {
    return HashMap$HashMap_init_$Init$_2(initialCapacity, objectCreate(protoOf(HashMap)));
  }
  function HashMap$HashMap_init_$Init$_3(original, $this) {
    HashMap$HashMap_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_1(original), $this);
    return $this;
  }
  function HashMap$HashMap_init_$Create$_1(original) {
    return HashMap$HashMap_init_$Init$_3(original, objectCreate(protoOf(HashMap)));
  }
  protoOf(HashMap).b2 = function (key) {
    return this.s4_1.u4(key);
  };
  protoOf(HashMap).c2 = function (value) {
    return this.s4_1.c2(value);
  };
  protoOf(HashMap).b4 = function () {
    return new HashMapKeys(this.s4_1);
  };
  protoOf(HashMap).c4 = function () {
    return new HashMapValues(this.s4_1);
  };
  protoOf(HashMap).g2 = function () {
    var tmp0_elvis_lhs = this.t4_1;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      // Inline function 'kotlin.also' call
      var this_0 = new HashMapEntrySet(this.s4_1);
      this.t4_1 = this_0;
      tmp = this_0;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  };
  protoOf(HashMap).d2 = function (key) {
    return this.s4_1.d2(key);
  };
  protoOf(HashMap).j2 = function (key, value) {
    return this.s4_1.j2(key, value);
  };
  protoOf(HashMap).z = function () {
    return this.s4_1.z();
  };
  protoOf(HashMap).k2 = function (from) {
    return this.s4_1.k2(from);
  };
  function HashMap() {
    this.t4_1 = null;
  }
  function HashMapKeys(backing) {
    AbstractMutableSet.call(this);
    this.v4_1 = backing;
  }
  protoOf(HashMapKeys).z = function () {
    return this.v4_1.z();
  };
  protoOf(HashMapKeys).r = function () {
    return this.v4_1.z() === 0;
  };
  protoOf(HashMapKeys).x1 = function (element) {
    return this.v4_1.u4(element);
  };
  protoOf(HashMapKeys).y = function (element) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(HashMapKeys).e1 = function (elements) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(HashMapKeys).t = function () {
    return this.v4_1.w4();
  };
  protoOf(HashMapKeys).o3 = function () {
    return this.v4_1.x4();
  };
  function HashMapValues(backing) {
    AbstractMutableCollection.call(this);
    this.y4_1 = backing;
  }
  protoOf(HashMapValues).z = function () {
    return this.y4_1.z();
  };
  protoOf(HashMapValues).r = function () {
    return this.y4_1.z() === 0;
  };
  protoOf(HashMapValues).z4 = function (element) {
    return this.y4_1.c2(element);
  };
  protoOf(HashMapValues).x1 = function (element) {
    if (!true)
      return false;
    return this.z4(element);
  };
  protoOf(HashMapValues).a5 = function (element) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(HashMapValues).y = function (element) {
    return this.a5(element);
  };
  protoOf(HashMapValues).b5 = function (elements) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(HashMapValues).e1 = function (elements) {
    return this.b5(elements);
  };
  protoOf(HashMapValues).t = function () {
    return this.y4_1.c5();
  };
  protoOf(HashMapValues).o3 = function () {
    return this.y4_1.x4();
  };
  function HashMapEntrySet(backing) {
    HashMapEntrySetBase.call(this, backing);
  }
  protoOf(HashMapEntrySet).t = function () {
    return this.e5_1.f5();
  };
  function HashMapEntrySetBase(backing) {
    AbstractMutableSet.call(this);
    this.e5_1 = backing;
  }
  protoOf(HashMapEntrySetBase).z = function () {
    return this.e5_1.z();
  };
  protoOf(HashMapEntrySetBase).r = function () {
    return this.e5_1.z() === 0;
  };
  protoOf(HashMapEntrySetBase).g5 = function (element) {
    return this.e5_1.i5(element);
  };
  protoOf(HashMapEntrySetBase).x1 = function (element) {
    if (!(!(element == null) && isInterface(element, Map$Entry)))
      return false;
    var tmp = ensureNotNull(element);
    return this.g5(isInterface(tmp, Map$Entry) ? tmp : THROW_CCE());
  };
  protoOf(HashMapEntrySetBase).h5 = function (element) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(HashMapEntrySetBase).y = function (element) {
    var tmp = ensureNotNull(element);
    return this.h5(isInterface(tmp, Map$Entry) ? tmp : THROW_CCE());
  };
  protoOf(HashMapEntrySetBase).e1 = function (elements) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(HashMapEntrySetBase).y1 = function (elements) {
    return this.e5_1.j5(elements);
  };
  protoOf(HashMapEntrySetBase).o3 = function () {
    return this.e5_1.x4();
  };
  function HashMapKeysDefault$iterator$1($entryIterator) {
    this.k5_1 = $entryIterator;
  }
  protoOf(HashMapKeysDefault$iterator$1).u = function () {
    return this.k5_1.u();
  };
  protoOf(HashMapKeysDefault$iterator$1).v = function () {
    return this.k5_1.v().z1();
  };
  function HashMapKeysDefault(backingMap) {
    AbstractMutableSet.call(this);
    this.l5_1 = backingMap;
  }
  protoOf(HashMapKeysDefault).m5 = function (element) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0('Add is not supported on keys');
  };
  protoOf(HashMapKeysDefault).y = function (element) {
    return this.m5(element);
  };
  protoOf(HashMapKeysDefault).u4 = function (element) {
    return this.l5_1.b2(element);
  };
  protoOf(HashMapKeysDefault).x1 = function (element) {
    if (!true)
      return false;
    return this.u4(element);
  };
  protoOf(HashMapKeysDefault).t = function () {
    var entryIterator = this.l5_1.g2().t();
    return new HashMapKeysDefault$iterator$1(entryIterator);
  };
  protoOf(HashMapKeysDefault).z = function () {
    return this.l5_1.z();
  };
  protoOf(HashMapKeysDefault).o3 = function () {
    return this.l5_1.o3();
  };
  function HashMapValuesDefault$iterator$1($entryIterator) {
    this.n5_1 = $entryIterator;
  }
  protoOf(HashMapValuesDefault$iterator$1).u = function () {
    return this.n5_1.u();
  };
  protoOf(HashMapValuesDefault$iterator$1).v = function () {
    return this.n5_1.v().a2();
  };
  function HashMapValuesDefault(backingMap) {
    AbstractMutableCollection.call(this);
    this.o5_1 = backingMap;
  }
  protoOf(HashMapValuesDefault).a5 = function (element) {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0('Add is not supported on values');
  };
  protoOf(HashMapValuesDefault).y = function (element) {
    return this.a5(element);
  };
  protoOf(HashMapValuesDefault).z4 = function (element) {
    return this.o5_1.c2(element);
  };
  protoOf(HashMapValuesDefault).x1 = function (element) {
    if (!true)
      return false;
    return this.z4(element);
  };
  protoOf(HashMapValuesDefault).t = function () {
    var entryIterator = this.o5_1.g2().t();
    return new HashMapValuesDefault$iterator$1(entryIterator);
  };
  protoOf(HashMapValuesDefault).z = function () {
    return this.o5_1.z();
  };
  protoOf(HashMapValuesDefault).o3 = function () {
    return this.o5_1.o3();
  };
  function HashSet$HashSet_init_$Init$(map, $this) {
    AbstractMutableSet.call($this);
    HashSet.call($this);
    $this.p5_1 = map;
    return $this;
  }
  function HashSet$HashSet_init_$Init$_0($this) {
    HashSet$HashSet_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$(), $this);
    return $this;
  }
  function HashSet$HashSet_init_$Create$() {
    return HashSet$HashSet_init_$Init$_0(objectCreate(protoOf(HashSet)));
  }
  function HashSet$HashSet_init_$Init$_1(elements, $this) {
    HashSet$HashSet_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_0(elements.z()), $this);
    var _iterator__ex2g4s = elements.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      $this.p5_1.j2(element, true);
    }
    return $this;
  }
  function HashSet$HashSet_init_$Create$_0(elements) {
    return HashSet$HashSet_init_$Init$_1(elements, objectCreate(protoOf(HashSet)));
  }
  function HashSet$HashSet_init_$Init$_2(initialCapacity, loadFactor, $this) {
    HashSet$HashSet_init_$Init$(InternalHashMap$InternalHashMap_init_$Create$_2(initialCapacity, loadFactor), $this);
    return $this;
  }
  function HashSet$HashSet_init_$Init$_3(initialCapacity, $this) {
    HashSet$HashSet_init_$Init$_2(initialCapacity, 1.0, $this);
    return $this;
  }
  function HashSet$HashSet_init_$Create$_1(initialCapacity) {
    return HashSet$HashSet_init_$Init$_3(initialCapacity, objectCreate(protoOf(HashSet)));
  }
  protoOf(HashSet).y = function (element) {
    return this.p5_1.j2(element, true) == null;
  };
  protoOf(HashSet).x1 = function (element) {
    return this.p5_1.u4(element);
  };
  protoOf(HashSet).r = function () {
    return this.p5_1.z() === 0;
  };
  protoOf(HashSet).t = function () {
    return this.p5_1.w4();
  };
  protoOf(HashSet).z = function () {
    return this.p5_1.z();
  };
  function HashSet() {
  }
  var InternalHashMap$Companion$instance;
  function InternalHashMap$Companion$computeHashSize($this, capacity) {
    return takeHighestOneBit(imul(coerceAtLeast(capacity, 1), 3));
  }
  function InternalHashMap$Companion$computeShift($this, hashSize) {
    // Inline function 'kotlin.countLeadingZeroBits' call
    return clz32(hashSize) + 1 | 0;
  }
  function InternalHashMap$EntryRef$checkForComodification($this) {
    if (!($this.a6_1.x5_1 === $this.c6_1))
      throw ConcurrentModificationException$ConcurrentModificationException_init_$Create$_0('The backing map has been modified after this entry was obtained.');
  }
  function InternalHashMap$InternalHashMap_init_$Init$($this) {
    InternalHashMap$InternalHashMap_init_$Init$_0(8, $this);
    return $this;
  }
  function InternalHashMap$InternalHashMap_init_$Create$() {
    return InternalHashMap$InternalHashMap_init_$Init$(objectCreate(protoOf(InternalHashMap)));
  }
  function InternalHashMap$InternalHashMap_init_$Init$_0(initialCapacity, $this) {
    InternalHashMap.call($this, arrayOfUninitializedElements(initialCapacity), null, new Int32Array(initialCapacity), new Int32Array(InternalHashMap$Companion$computeHashSize(InternalHashMap$Companion$instance, initialCapacity)), 2, 0);
    return $this;
  }
  function InternalHashMap$InternalHashMap_init_$Create$_0(initialCapacity) {
    return InternalHashMap$InternalHashMap_init_$Init$_0(initialCapacity, objectCreate(protoOf(InternalHashMap)));
  }
  function InternalHashMap$InternalHashMap_init_$Init$_1(original, $this) {
    InternalHashMap$InternalHashMap_init_$Init$_0(original.z(), $this);
    $this.k2(original);
    return $this;
  }
  function InternalHashMap$InternalHashMap_init_$Create$_1(original) {
    return InternalHashMap$InternalHashMap_init_$Init$_1(original, objectCreate(protoOf(InternalHashMap)));
  }
  function InternalHashMap$InternalHashMap_init_$Init$_2(initialCapacity, loadFactor, $this) {
    InternalHashMap$InternalHashMap_init_$Init$_0(initialCapacity, $this);
    // Inline function 'kotlin.require' call
    if (!(loadFactor > 0)) {
      var message = 'Non-positive load factor: ' + loadFactor;
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    return $this;
  }
  function InternalHashMap$InternalHashMap_init_$Create$_2(initialCapacity, loadFactor) {
    return InternalHashMap$InternalHashMap_init_$Init$_2(initialCapacity, loadFactor, objectCreate(protoOf(InternalHashMap)));
  }
  function InternalHashMap$_get_capacity__buo70k($this) {
    return $this.q5_1.length;
  }
  function InternalHashMap$_get_hashSize__jh291t($this) {
    return $this.t5_1.length;
  }
  function InternalHashMap$registerModification($this) {
    $this.x5_1 = $this.x5_1 + 1 | 0;
  }
  function InternalHashMap$ensureExtraCapacity($this, n) {
    if (InternalHashMap$shouldCompact($this, n)) {
      InternalHashMap$compact($this, true);
    } else {
      InternalHashMap$ensureCapacity($this, $this.v5_1 + n | 0);
    }
  }
  function InternalHashMap$shouldCompact($this, extraCapacity) {
    var spareCapacity = InternalHashMap$_get_capacity__buo70k($this) - $this.v5_1 | 0;
    var gaps = $this.v5_1 - $this.z() | 0;
    return spareCapacity < extraCapacity && (gaps + spareCapacity | 0) >= extraCapacity && gaps >= (InternalHashMap$_get_capacity__buo70k($this) / 4 | 0);
  }
  function InternalHashMap$ensureCapacity($this, minCapacity) {
    if (minCapacity < 0)
      throw RuntimeException$RuntimeException_init_$Create$_0('too many elements');
    if (minCapacity > InternalHashMap$_get_capacity__buo70k($this)) {
      var newSize = AbstractList$Companion$instance.d6(InternalHashMap$_get_capacity__buo70k($this), minCapacity);
      $this.q5_1 = copyOfUninitializedElements($this.q5_1, newSize);
      var tmp0_safe_receiver = $this.r5_1;
      $this.r5_1 = tmp0_safe_receiver == null ? null : copyOfUninitializedElements(tmp0_safe_receiver, newSize);
      $this.s5_1 = copyOf($this.s5_1, newSize);
      var newHashSize = InternalHashMap$Companion$computeHashSize(InternalHashMap$Companion$instance, newSize);
      if (newHashSize > InternalHashMap$_get_hashSize__jh291t($this)) {
        InternalHashMap$rehash($this, newHashSize);
      }
    }
  }
  function InternalHashMap$allocateValuesArray($this) {
    var curValuesArray = $this.r5_1;
    if (!(curValuesArray == null))
      return curValuesArray;
    var newValuesArray = arrayOfUninitializedElements(InternalHashMap$_get_capacity__buo70k($this));
    $this.r5_1 = newValuesArray;
    return newValuesArray;
  }
  function InternalHashMap$hash($this, key) {
    return key == null ? 0 : imul(hashCode_0(key), -1640531527) >>> $this.w5_1 | 0;
  }
  function InternalHashMap$compact($this, updateHashArray) {
    var i = 0;
    var j = 0;
    var valuesArray = $this.r5_1;
    while (i < $this.v5_1) {
      var hash = $this.s5_1[i];
      if (hash >= 0) {
        $this.q5_1[j] = $this.q5_1[i];
        if (!(valuesArray == null)) {
          valuesArray[j] = valuesArray[i];
        }
        if (updateHashArray) {
          $this.s5_1[j] = hash;
          $this.t5_1[hash] = j + 1 | 0;
        }
        j = j + 1 | 0;
      }
      i = i + 1 | 0;
    }
    resetRange($this.q5_1, j, $this.v5_1);
    if (valuesArray == null)
      null;
    else {
      resetRange(valuesArray, j, $this.v5_1);
    }
    $this.v5_1 = j;
  }
  function InternalHashMap$rehash($this, newHashSize) {
    InternalHashMap$registerModification($this);
    if ($this.v5_1 > $this.y5_1) {
      InternalHashMap$compact($this, false);
    }
    $this.t5_1 = new Int32Array(newHashSize);
    $this.w5_1 = InternalHashMap$Companion$computeShift(InternalHashMap$Companion$instance, newHashSize);
    var i = 0;
    while (i < $this.v5_1) {
      var _unary__edvuaz = i;
      i = _unary__edvuaz + 1 | 0;
      if (!InternalHashMap$putRehash($this, _unary__edvuaz)) {
        throw IllegalStateException$IllegalStateException_init_$Create$_0('This cannot happen with fixed magic multiplier and grow-only hash array. Have object hashCodes changed?');
      }
    }
  }
  function InternalHashMap$putRehash($this, i) {
    var hash = InternalHashMap$hash($this, $this.q5_1[i]);
    var probesLeft = $this.u5_1;
    while (true) {
      var index = $this.t5_1[hash];
      if (index === 0) {
        $this.t5_1[hash] = i + 1 | 0;
        $this.s5_1[i] = hash;
        return true;
      }
      probesLeft = probesLeft - 1 | 0;
      if (probesLeft < 0)
        return false;
      var _unary__edvuaz = hash;
      hash = _unary__edvuaz - 1 | 0;
      if (_unary__edvuaz === 0)
        hash = InternalHashMap$_get_hashSize__jh291t($this) - 1 | 0;
    }
  }
  function InternalHashMap$findKey($this, key) {
    var hash = InternalHashMap$hash($this, key);
    var probesLeft = $this.u5_1;
    while (true) {
      var index = $this.t5_1[hash];
      if (index === 0)
        return -1;
      if (equals($this.q5_1[index - 1 | 0], key))
        return index - 1 | 0;
      probesLeft = probesLeft - 1 | 0;
      if (probesLeft < 0)
        return -1;
      var _unary__edvuaz = hash;
      hash = _unary__edvuaz - 1 | 0;
      if (_unary__edvuaz === 0)
        hash = InternalHashMap$_get_hashSize__jh291t($this) - 1 | 0;
    }
  }
  function InternalHashMap$findValue($this, value) {
    var i = $this.v5_1;
    $l$loop: while (true) {
      i = i - 1 | 0;
      if (!(i >= 0)) {
        break $l$loop;
      }
      if ($this.s5_1[i] >= 0 && equals(ensureNotNull($this.r5_1)[i], value))
        return i;
    }
    return -1;
  }
  function InternalHashMap$addKey($this, key) {
    $this.x4();
    retry: while (true) {
      var hash = InternalHashMap$hash($this, key);
      var tentativeMaxProbeDistance = coerceAtMost(imul($this.u5_1, 2), InternalHashMap$_get_hashSize__jh291t($this) / 2 | 0);
      var probeDistance = 0;
      while (true) {
        var index = $this.t5_1[hash];
        if (index === 0) {
          if ($this.v5_1 >= InternalHashMap$_get_capacity__buo70k($this)) {
            InternalHashMap$ensureExtraCapacity($this, 1);
            continue retry;
          }
          var _unary__edvuaz = $this.v5_1;
          $this.v5_1 = _unary__edvuaz + 1 | 0;
          var putIndex = _unary__edvuaz;
          $this.q5_1[putIndex] = key;
          $this.s5_1[putIndex] = hash;
          $this.t5_1[hash] = putIndex + 1 | 0;
          $this.y5_1 = $this.y5_1 + 1 | 0;
          InternalHashMap$registerModification($this);
          if (probeDistance > $this.u5_1)
            $this.u5_1 = probeDistance;
          return putIndex;
        }
        if (equals($this.q5_1[index - 1 | 0], key)) {
          return -index | 0;
        }
        probeDistance = probeDistance + 1 | 0;
        if (probeDistance > tentativeMaxProbeDistance) {
          InternalHashMap$rehash($this, imul(InternalHashMap$_get_hashSize__jh291t($this), 2));
          continue retry;
        }
        var _unary__edvuaz_0 = hash;
        hash = _unary__edvuaz_0 - 1 | 0;
        if (_unary__edvuaz_0 === 0)
          hash = InternalHashMap$_get_hashSize__jh291t($this) - 1 | 0;
      }
    }
  }
  function InternalHashMap$contentEquals($this, other) {
    return $this.y5_1 === other.z() && $this.j5(other.g2());
  }
  function InternalHashMap$putEntry($this, entry) {
    var index = InternalHashMap$addKey($this, entry.z1());
    var valuesArray = InternalHashMap$allocateValuesArray($this);
    if (index >= 0) {
      valuesArray[index] = entry.a2();
      return true;
    }
    var oldValue = valuesArray[(-index | 0) - 1 | 0];
    if (!equals(entry.a2(), oldValue)) {
      valuesArray[(-index | 0) - 1 | 0] = entry.a2();
      return true;
    }
    return false;
  }
  function InternalHashMap$putAllEntries($this, from) {
    if (from.r())
      return false;
    InternalHashMap$ensureExtraCapacity($this, from.z());
    var it = from.t();
    var updated = false;
    while (it.u()) {
      if (InternalHashMap$putEntry($this, it.v()))
        updated = true;
    }
    return updated;
  }
  function InternalHashMap$Companion() {
    this.e6_1 = -1640531527;
    this.f6_1 = 8;
    this.g6_1 = 2;
    this.h6_1 = -1;
  }
  function InternalHashMap$Itr(map) {
    this.i6_1 = map;
    this.j6_1 = 0;
    this.k6_1 = -1;
    this.l6_1 = this.i6_1.x5_1;
    this.m6();
  }
  protoOf(InternalHashMap$Itr).m6 = function () {
    while (this.j6_1 < this.i6_1.v5_1 && this.i6_1.s5_1[this.j6_1] < 0) {
      this.j6_1 = this.j6_1 + 1 | 0;
    }
  };
  protoOf(InternalHashMap$Itr).u = function () {
    return this.j6_1 < this.i6_1.v5_1;
  };
  protoOf(InternalHashMap$Itr).n6 = function () {
    if (!(this.i6_1.x5_1 === this.l6_1))
      throw ConcurrentModificationException$ConcurrentModificationException_init_$Create$();
  };
  function InternalHashMap$KeysItr(map) {
    InternalHashMap$Itr.call(this, map);
  }
  protoOf(InternalHashMap$KeysItr).v = function () {
    this.n6();
    if (this.j6_1 >= this.i6_1.v5_1)
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.j6_1;
    this.j6_1 = _unary__edvuaz + 1 | 0;
    this.k6_1 = _unary__edvuaz;
    var result = this.i6_1.q5_1[this.k6_1];
    this.m6();
    return result;
  };
  function InternalHashMap$ValuesItr(map) {
    InternalHashMap$Itr.call(this, map);
  }
  protoOf(InternalHashMap$ValuesItr).v = function () {
    this.n6();
    if (this.j6_1 >= this.i6_1.v5_1)
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.j6_1;
    this.j6_1 = _unary__edvuaz + 1 | 0;
    this.k6_1 = _unary__edvuaz;
    var result = ensureNotNull(this.i6_1.r5_1)[this.k6_1];
    this.m6();
    return result;
  };
  function InternalHashMap$EntriesItr(map) {
    InternalHashMap$Itr.call(this, map);
  }
  protoOf(InternalHashMap$EntriesItr).v = function () {
    this.n6();
    if (this.j6_1 >= this.i6_1.v5_1)
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.j6_1;
    this.j6_1 = _unary__edvuaz + 1 | 0;
    this.k6_1 = _unary__edvuaz;
    var result = new InternalHashMap$EntryRef(this.i6_1, this.k6_1);
    this.m6();
    return result;
  };
  protoOf(InternalHashMap$EntriesItr).a7 = function () {
    if (this.j6_1 >= this.i6_1.v5_1)
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.j6_1;
    this.j6_1 = _unary__edvuaz + 1 | 0;
    this.k6_1 = _unary__edvuaz;
    // Inline function 'kotlin.hashCode' call
    var tmp0_safe_receiver = this.i6_1.q5_1[this.k6_1];
    var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : hashCode_0(tmp0_safe_receiver);
    var tmp = tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
    // Inline function 'kotlin.hashCode' call
    var tmp0_safe_receiver_0 = ensureNotNull(this.i6_1.r5_1)[this.k6_1];
    var tmp1_elvis_lhs_0 = tmp0_safe_receiver_0 == null ? null : hashCode_0(tmp0_safe_receiver_0);
    var result = tmp ^ (tmp1_elvis_lhs_0 == null ? 0 : tmp1_elvis_lhs_0);
    this.m6();
    return result;
  };
  protoOf(InternalHashMap$EntriesItr).b7 = function (sb) {
    if (this.j6_1 >= this.i6_1.v5_1)
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.j6_1;
    this.j6_1 = _unary__edvuaz + 1 | 0;
    this.k6_1 = _unary__edvuaz;
    var key = this.i6_1.q5_1[this.k6_1];
    if (equals(key, this.i6_1))
      sb.q('(this Map)');
    else
      sb.w(key);
    sb.s(Char$__init__impl__fq95zl(61));
    var value = ensureNotNull(this.i6_1.r5_1)[this.k6_1];
    if (equals(value, this.i6_1))
      sb.q('(this Map)');
    else
      sb.w(value);
    this.m6();
  };
  function InternalHashMap$EntryRef(map, index) {
    this.a6_1 = map;
    this.b6_1 = index;
    this.c6_1 = this.a6_1.x5_1;
  }
  protoOf(InternalHashMap$EntryRef).z1 = function () {
    InternalHashMap$EntryRef$checkForComodification(this);
    return this.a6_1.q5_1[this.b6_1];
  };
  protoOf(InternalHashMap$EntryRef).a2 = function () {
    InternalHashMap$EntryRef$checkForComodification(this);
    return ensureNotNull(this.a6_1.r5_1)[this.b6_1];
  };
  protoOf(InternalHashMap$EntryRef).equals = function (other) {
    var tmp;
    var tmp_0;
    if (!(other == null) && isInterface(other, Map$Entry)) {
      tmp_0 = equals(other.z1(), this.z1());
    } else {
      tmp_0 = false;
    }
    if (tmp_0) {
      tmp = equals(other.a2(), this.a2());
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(InternalHashMap$EntryRef).hashCode = function () {
    // Inline function 'kotlin.hashCode' call
    var tmp0_safe_receiver = this.z1();
    var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : hashCode_0(tmp0_safe_receiver);
    var tmp = tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
    // Inline function 'kotlin.hashCode' call
    var tmp0_safe_receiver_0 = this.a2();
    var tmp1_elvis_lhs_0 = tmp0_safe_receiver_0 == null ? null : hashCode_0(tmp0_safe_receiver_0);
    return tmp ^ (tmp1_elvis_lhs_0 == null ? 0 : tmp1_elvis_lhs_0);
  };
  protoOf(InternalHashMap$EntryRef).toString = function () {
    return toString_0(this.z1()) + '=' + toString_0(this.a2());
  };
  function InternalHashMap(keysArray, valuesArray, presenceArray, hashArray, maxProbeDistance, length) {
    this.q5_1 = keysArray;
    this.r5_1 = valuesArray;
    this.s5_1 = presenceArray;
    this.t5_1 = hashArray;
    this.u5_1 = maxProbeDistance;
    this.v5_1 = length;
    this.w5_1 = InternalHashMap$Companion$computeShift(InternalHashMap$Companion$instance, InternalHashMap$_get_hashSize__jh291t(this));
    this.x5_1 = 0;
    this.y5_1 = 0;
    this.z5_1 = false;
  }
  protoOf(InternalHashMap).z = function () {
    return this.y5_1;
  };
  protoOf(InternalHashMap).c2 = function (value) {
    return InternalHashMap$findValue(this, value) >= 0;
  };
  protoOf(InternalHashMap).d2 = function (key) {
    var index = InternalHashMap$findKey(this, key);
    if (index < 0)
      return null;
    return ensureNotNull(this.r5_1)[index];
  };
  protoOf(InternalHashMap).u4 = function (key) {
    return InternalHashMap$findKey(this, key) >= 0;
  };
  protoOf(InternalHashMap).j2 = function (key, value) {
    var index = InternalHashMap$addKey(this, key);
    var valuesArray = InternalHashMap$allocateValuesArray(this);
    if (index < 0) {
      var oldValue = valuesArray[(-index | 0) - 1 | 0];
      valuesArray[(-index | 0) - 1 | 0] = value;
      return oldValue;
    } else {
      valuesArray[index] = value;
      return null;
    }
  };
  protoOf(InternalHashMap).k2 = function (from) {
    this.x4();
    InternalHashMap$putAllEntries(this, from.g2());
  };
  protoOf(InternalHashMap).equals = function (other) {
    var tmp;
    if (other === this) {
      tmp = true;
    } else {
      var tmp_0;
      if (!(other == null) && isInterface(other, KtMap)) {
        tmp_0 = InternalHashMap$contentEquals(this, other);
      } else {
        tmp_0 = false;
      }
      tmp = tmp_0;
    }
    return tmp;
  };
  protoOf(InternalHashMap).hashCode = function () {
    var result = 0;
    var it = this.f5();
    while (it.u()) {
      result = result + it.a7() | 0;
    }
    return result;
  };
  protoOf(InternalHashMap).toString = function () {
    var sb = StringBuilder$StringBuilder_init_$Create$(2 + imul(this.y5_1, 3) | 0);
    sb.q('{');
    var i = 0;
    var it = this.f5();
    while (it.u()) {
      if (i > 0) {
        sb.q(', ');
      }
      it.b7(sb);
      i = i + 1 | 0;
    }
    sb.q('}');
    return sb.toString();
  };
  protoOf(InternalHashMap).x4 = function () {
    if (this.z5_1)
      throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$();
  };
  protoOf(InternalHashMap).i5 = function (entry) {
    var index = InternalHashMap$findKey(this, entry.z1());
    if (index < 0)
      return false;
    return equals(ensureNotNull(this.r5_1)[index], entry.a2());
  };
  protoOf(InternalHashMap).c7 = function (entry) {
    return this.i5(isInterface(entry, Map$Entry) ? entry : THROW_CCE());
  };
  protoOf(InternalHashMap).w4 = function () {
    return new InternalHashMap$KeysItr(this);
  };
  protoOf(InternalHashMap).c5 = function () {
    return new InternalHashMap$ValuesItr(this);
  };
  protoOf(InternalHashMap).f5 = function () {
    return new InternalHashMap$EntriesItr(this);
  };
  function InternalMap() {
  }
  function LinkedHashMap$LinkedHashMap_init_$Init$($this) {
    HashMap$HashMap_init_$Init$_0($this);
    LinkedHashMap.call($this);
    return $this;
  }
  function LinkedHashMap$LinkedHashMap_init_$Create$() {
    return LinkedHashMap$LinkedHashMap_init_$Init$(objectCreate(protoOf(LinkedHashMap)));
  }
  function LinkedHashMap$LinkedHashMap_init_$Init$_0(initialCapacity, $this) {
    HashMap$HashMap_init_$Init$_2(initialCapacity, $this);
    LinkedHashMap.call($this);
    return $this;
  }
  function LinkedHashMap$LinkedHashMap_init_$Create$_0(initialCapacity) {
    return LinkedHashMap$LinkedHashMap_init_$Init$_0(initialCapacity, objectCreate(protoOf(LinkedHashMap)));
  }
  function LinkedHashMap$LinkedHashMap_init_$Init$_1(original, $this) {
    HashMap$HashMap_init_$Init$_3(original, $this);
    LinkedHashMap.call($this);
    return $this;
  }
  function LinkedHashMap$LinkedHashMap_init_$Create$_1(original) {
    return LinkedHashMap$LinkedHashMap_init_$Init$_1(original, objectCreate(protoOf(LinkedHashMap)));
  }
  protoOf(LinkedHashMap).o3 = function () {
    return this.s4_1.x4();
  };
  function LinkedHashMap() {
  }
  function LinkedHashSet$LinkedHashSet_init_$Init$($this) {
    HashSet$HashSet_init_$Init$_0($this);
    LinkedHashSet.call($this);
    return $this;
  }
  function LinkedHashSet$LinkedHashSet_init_$Create$() {
    return LinkedHashSet$LinkedHashSet_init_$Init$(objectCreate(protoOf(LinkedHashSet)));
  }
  function LinkedHashSet$LinkedHashSet_init_$Init$_0(elements, $this) {
    HashSet$HashSet_init_$Init$_1(elements, $this);
    LinkedHashSet.call($this);
    return $this;
  }
  function LinkedHashSet$LinkedHashSet_init_$Create$_0(elements) {
    return LinkedHashSet$LinkedHashSet_init_$Init$_0(elements, objectCreate(protoOf(LinkedHashSet)));
  }
  function LinkedHashSet$LinkedHashSet_init_$Init$_1(initialCapacity, loadFactor, $this) {
    HashSet$HashSet_init_$Init$_2(initialCapacity, loadFactor, $this);
    LinkedHashSet.call($this);
    return $this;
  }
  function LinkedHashSet$LinkedHashSet_init_$Init$_2(initialCapacity, $this) {
    LinkedHashSet$LinkedHashSet_init_$Init$_1(initialCapacity, 1.0, $this);
    return $this;
  }
  function LinkedHashSet$LinkedHashSet_init_$Create$_1(initialCapacity) {
    return LinkedHashSet$LinkedHashSet_init_$Init$_2(initialCapacity, objectCreate(protoOf(LinkedHashSet)));
  }
  protoOf(LinkedHashSet).o3 = function () {
    return this.p5_1.x4();
  };
  function LinkedHashSet() {
  }
  function CoroutineImpl(resultContinuation) {
    InterceptedCoroutine.call(this);
    this.l7_1 = resultContinuation;
    this.m7_1 = 0;
    this.n7_1 = 0;
    this.o7_1 = null;
    this.p7_1 = null;
    this.q7_1 = null;
    var tmp0_safe_receiver = this.l7_1;
    this.r7_1 = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.s7();
  }
  protoOf(CoroutineImpl).s7 = function () {
    return ensureNotNull(this.r7_1);
  };
  protoOf(CoroutineImpl).t7 = function (result) {
    var current = this;
    // Inline function 'kotlin.Result.getOrNull' call
    var currentResult = Result$__get_isFailure__impl__57ml9p(result) ? null : Result$__get_value__impl__988e58(result);
    var currentException = Result$exceptionOrNull_impl_zaq091(result);
    while (true) {
      // Inline function 'kotlin.with' call
      var $this$with = current;
      if (currentException == null) {
        $this$with.o7_1 = currentResult;
      } else {
        $this$with.m7_1 = $this$with.n7_1;
        $this$with.p7_1 = currentException;
      }
      try {
        var outcome = $this$with.u7();
        if (outcome === get_COROUTINE_SUSPENDED())
          return Unit$instance;
        currentResult = outcome;
        currentException = null;
      } catch ($p) {
        var exception = $p;
        currentResult = null;
        // Inline function 'kotlin.js.unsafeCast' call
        currentException = exception;
      }
      $this$with.w7();
      var completion = ensureNotNull($this$with.l7_1);
      if (completion instanceof CoroutineImpl) {
        current = completion;
      } else {
        if (!(currentException == null)) {
          // Inline function 'kotlin.coroutines.resumeWithException' call
          // Inline function 'kotlin.Result$Companion.failure' call
          var exception_0 = currentException;
          var tmp$ret$5 = Result$__init__impl__6qmjmw(createFailure(exception_0));
          completion.x7(tmp$ret$5);
        } else {
          // Inline function 'kotlin.coroutines.resume' call
          // Inline function 'kotlin.Result$Companion.success' call
          var value = currentResult;
          var tmp$ret$7 = Result$__init__impl__6qmjmw(value);
          completion.x7(tmp$ret$7);
        }
        return Unit$instance;
      }
    }
  };
  protoOf(CoroutineImpl).x7 = function (result) {
    return this.t7(result);
  };
  var CompletedContinuation$instance;
  function CompletedContinuation() {
  }
  protoOf(CompletedContinuation).s7 = function () {
    // Inline function 'kotlin.error' call
    var message = 'This continuation is already complete';
    throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
  };
  protoOf(CompletedContinuation).t7 = function (result) {
    // Inline function 'kotlin.error' call
    var message = 'This continuation is already complete';
    throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
  };
  protoOf(CompletedContinuation).x7 = function (result) {
    return this.t7(result);
  };
  protoOf(CompletedContinuation).toString = function () {
    return 'This continuation is already complete';
  };
  function InterceptedCoroutine() {
    this.v7_1 = null;
  }
  protoOf(InterceptedCoroutine).w7 = function () {
    var intercepted = this.v7_1;
    if (!(intercepted == null) && !(intercepted === this)) {
      ensureNotNull(this.s7().y7(ContinuationInterceptor$Key$instance)).z7(intercepted);
    }
    this.v7_1 = CompletedContinuation$instance;
  };
  function startCoroutineUninterceptedOrReturnNonGeneratorVersion(_this__u8e3s4, receiver, param, completion) {
    var tmp;
    if (!(completion instanceof InterceptedCoroutine)) {
      tmp = createSimpleCoroutineForSuspendFunction(completion);
    } else {
      tmp = completion;
    }
    var wrappedCompletion = tmp;
    // Inline function 'kotlin.js.asDynamic' call
    var a = _this__u8e3s4;
    return typeof a === 'function' ? a(receiver, param, wrappedCompletion) : _this__u8e3s4.a8(receiver, param, wrappedCompletion);
  }
  function createSimpleCoroutineForSuspendFunction(completion) {
    return new createSimpleCoroutineForSuspendFunction$1(completion);
  }
  function invokeSuspendSuperTypeWithReceiverAndParam(_this__u8e3s4, receiver, param, completion) {
    throw new NotImplementedError('It is intrinsic method');
  }
  function createSimpleCoroutineForSuspendFunction$1($completion) {
    CoroutineImpl.call(this, isInterface($completion, Continuation) ? $completion : THROW_CCE());
  }
  protoOf(createSimpleCoroutineForSuspendFunction$1).u7 = function () {
    if (this.p7_1 != null)
      throw this.p7_1;
    return this.o7_1;
  };
  function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$($this) {
    RuntimeException$RuntimeException_init_$Init$($this);
    NoWhenBranchMatchedException.call($this);
    return $this;
  }
  function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$() {
    var tmp = NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$(objectCreate(protoOf(NoWhenBranchMatchedException)));
    captureStack(tmp, NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$);
    return tmp;
  }
  function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$_0(message, $this) {
    RuntimeException$RuntimeException_init_$Init$_0(message, $this);
    NoWhenBranchMatchedException.call($this);
    return $this;
  }
  function NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$_0(message) {
    var tmp = NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Init$_0(message, objectCreate(protoOf(NoWhenBranchMatchedException)));
    captureStack(tmp, NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$_0);
    return tmp;
  }
  function NoWhenBranchMatchedException() {
    captureStack(this, NoWhenBranchMatchedException);
  }
  function AssertionError$AssertionError_init_$Init$($this) {
    Error$Error_init_$Init$($this);
    AssertionError.call($this);
    return $this;
  }
  function AssertionError$AssertionError_init_$Create$() {
    var tmp = AssertionError$AssertionError_init_$Init$(objectCreate(protoOf(AssertionError)));
    captureStack(tmp, AssertionError$AssertionError_init_$Create$);
    return tmp;
  }
  function AssertionError$AssertionError_init_$Init$_0(message, $this) {
    var tmp = message == null ? null : toString_1(message);
    Error$Error_init_$Init$_1(tmp, message instanceof Error ? message : null, $this);
    AssertionError.call($this);
    return $this;
  }
  function AssertionError$AssertionError_init_$Create$_0(message) {
    var tmp = AssertionError$AssertionError_init_$Init$_0(message, objectCreate(protoOf(AssertionError)));
    captureStack(tmp, AssertionError$AssertionError_init_$Create$_0);
    return tmp;
  }
  function AssertionError() {
    captureStack(this, AssertionError);
  }
  function throwNoWhenBranchMatchedException(subject) {
    var tmp0_elvis_lhs = getKClassFromExpression(subject).o();
    throw NoWhenBranchMatchedException$NoWhenBranchMatchedException_init_$Create$_0('No branch matched for subject: ' + toString_1(tmp0_elvis_lhs == null ? subject : tmp0_elvis_lhs));
  }
  function fillFrom(src, dst) {
    var srcLen = src.length;
    var dstLen = dst.length;
    var index = 0;
    // Inline function 'kotlin.js.unsafeCast' call
    var arr = dst;
    while (index < srcLen && index < dstLen) {
      var tmp = index;
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      arr[tmp] = src[_unary__edvuaz];
    }
    return dst;
  }
  function arrayCopyResize(source, newSize, defaultValue) {
    // Inline function 'kotlin.js.unsafeCast' call
    var result = source.slice(0, newSize);
    // Inline function 'kotlin.copyArrayType' call
    if (source.$type$ !== undefined) {
      result.$type$ = source.$type$;
    }
    var index = source.length;
    if (newSize > index) {
      // Inline function 'kotlin.js.asDynamic' call
      result.length = newSize;
      while (index < newSize) {
        var _unary__edvuaz = index;
        index = _unary__edvuaz + 1 | 0;
        result[_unary__edvuaz] = defaultValue;
      }
    }
    return result;
  }
  function lazy(mode, initializer) {
    return new UnsafeLazyImpl(initializer);
  }
  function lazy_0(initializer) {
    return new UnsafeLazyImpl(initializer);
  }
  function get_sign(_this__u8e3s4) {
    return convertToInt(bitwiseOr(shiftRight(_this__u8e3s4, 63), shiftRightUnsigned(negate(_this__u8e3s4), 63)));
  }
  function abs(n) {
    return compare(n, new Long(0, 0)) < 0 ? negate(n) : n;
  }
  function roundToLong(_this__u8e3s4) {
    var tmp;
    if (isNaN_0(_this__u8e3s4)) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Cannot round NaN value.');
    } else if (_this__u8e3s4 > toNumber(new Long(-1, 2147483647))) {
      tmp = new Long(-1, 2147483647);
    } else if (_this__u8e3s4 < toNumber(new Long(0, -2147483648))) {
      tmp = new Long(0, -2147483648);
    } else {
      tmp = numberToLong(Math.round(_this__u8e3s4));
    }
    return tmp;
  }
  function abs_0(n) {
    return n < 0 ? -n | 0 : n;
  }
  function get_js(_this__u8e3s4) {
    return (_this__u8e3s4 instanceof KClassImpl ? _this__u8e3s4 : THROW_CCE()).j8();
  }
  function KClass() {
  }
  function KClassImpl() {
  }
  protoOf(KClassImpl).n = function () {
    return null;
  };
  protoOf(KClassImpl).equals = function (other) {
    var tmp;
    if (other instanceof NothingKClassImpl) {
      tmp = false;
    } else {
      if (other instanceof KClassImpl) {
        tmp = (equals(this.j8(), other.j8()) && this.o() == other.o());
      } else {
        tmp = false;
      }
    }
    return tmp;
  };
  protoOf(KClassImpl).hashCode = function () {
    var tmp0_safe_receiver = this.o();
    var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : getStringHashCode(tmp0_safe_receiver);
    return tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs;
  };
  protoOf(KClassImpl).toString = function () {
    return 'class ' + this.o();
  };
  var NothingKClassImpl$instance;
  function NothingKClassImpl$getInstance() {
    if (NothingKClassImpl$instance == null)
      new NothingKClassImpl();
    return NothingKClassImpl$instance;
  }
  function NothingKClassImpl() {
    NothingKClassImpl$instance = this;
    KClassImpl.call(this);
    this.l8_1 = 'Nothing';
  }
  protoOf(NothingKClassImpl).o = function () {
    return this.l8_1;
  };
  protoOf(NothingKClassImpl).k8 = function (value) {
    return false;
  };
  protoOf(NothingKClassImpl).j8 = function () {
    throw UnsupportedOperationException$UnsupportedOperationException_init_$Create$_0("There's no native JS class for Nothing type");
  };
  protoOf(NothingKClassImpl).equals = function (other) {
    return other === this;
  };
  protoOf(NothingKClassImpl).hashCode = function () {
    return 0;
  };
  function PrimitiveKClassImpl(jClass, simpleName, isInstanceFunction) {
    KClassImpl.call(this);
    this.m8_1 = jClass;
    this.n8_1 = simpleName;
    this.o8_1 = isInstanceFunction;
  }
  protoOf(PrimitiveKClassImpl).j8 = function () {
    return this.m8_1;
  };
  protoOf(PrimitiveKClassImpl).o = function () {
    return this.n8_1;
  };
  protoOf(PrimitiveKClassImpl).k8 = function (value) {
    return this.o8_1(value);
  };
  function SimpleKClassImpl(jClass) {
    KClassImpl.call(this);
    this.p8_1 = jClass;
    // Inline function 'kotlin.js.asDynamic' call
    var tmp0_safe_receiver = this.p8_1.$metadata$;
    // Inline function 'kotlin.js.unsafeCast' call
    this.q8_1 = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.simpleName;
  }
  protoOf(SimpleKClassImpl).j8 = function () {
    return this.p8_1;
  };
  protoOf(SimpleKClassImpl).o = function () {
    return this.q8_1;
  };
  protoOf(SimpleKClassImpl).k8 = function (value) {
    return jsIsType(value, this.p8_1);
  };
  function KProperty1() {
  }
  function createKType(classifier, arguments_0, isMarkedNullable) {
    return new KTypeImpl(classifier, asList(arguments_0), isMarkedNullable);
  }
  function get_functionClasses() {
    _init_properties_primitives_kt__3fums4();
    return functionClasses;
  }
  var functionClasses;
  var PrimitiveClasses$instance;
  function PrimitiveClasses$getInstance() {
    if (PrimitiveClasses$instance == null)
      new PrimitiveClasses();
    return PrimitiveClasses$instance;
  }
  function PrimitiveClasses$PrimitiveClasses$anyClass$lambda(it) {
    return !(it == null);
  }
  function PrimitiveClasses$PrimitiveClasses$numberClass$lambda(it) {
    return isNumber(it);
  }
  function PrimitiveClasses$PrimitiveClasses$booleanClass$lambda(it) {
    return !(it == null) && typeof it === 'boolean';
  }
  function PrimitiveClasses$PrimitiveClasses$byteClass$lambda(it) {
    return !(it == null) && typeof it === 'number';
  }
  function PrimitiveClasses$PrimitiveClasses$shortClass$lambda(it) {
    return !(it == null) && typeof it === 'number';
  }
  function PrimitiveClasses$PrimitiveClasses$intClass$lambda(it) {
    return !(it == null) && typeof it === 'number';
  }
  function PrimitiveClasses$PrimitiveClasses$longClass$lambda(it) {
    return it instanceof Long;
  }
  function PrimitiveClasses$PrimitiveClasses$floatClass$lambda(it) {
    return !(it == null) && typeof it === 'number';
  }
  function PrimitiveClasses$PrimitiveClasses$doubleClass$lambda(it) {
    return !(it == null) && typeof it === 'number';
  }
  function PrimitiveClasses$PrimitiveClasses$arrayClass$lambda(it) {
    return !(it == null) && isArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$stringClass$lambda(it) {
    return !(it == null) && typeof it === 'string';
  }
  function PrimitiveClasses$PrimitiveClasses$throwableClass$lambda(it) {
    return it instanceof Error;
  }
  function PrimitiveClasses$PrimitiveClasses$booleanArrayClass$lambda(it) {
    return !(it == null) && isBooleanArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$charArrayClass$lambda(it) {
    return !(it == null) && isCharArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$byteArrayClass$lambda(it) {
    return !(it == null) && isByteArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$shortArrayClass$lambda(it) {
    return !(it == null) && isShortArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$intArrayClass$lambda(it) {
    return !(it == null) && isIntArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$bigintClass$lambda(it) {
    return typeof it === 'bigint';
  }
  function PrimitiveClasses$PrimitiveClasses$longArrayClass$lambda(it) {
    return !(it == null) && isLongArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$floatArrayClass$lambda(it) {
    return !(it == null) && isFloatArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$doubleArrayClass$lambda(it) {
    return !(it == null) && isDoubleArray(it);
  }
  function PrimitiveClasses$PrimitiveClasses$functionClass$lambda($arity) {
    return function (it) {
      var tmp;
      if (typeof it === 'function') {
        // Inline function 'kotlin.js.asDynamic' call
        tmp = it.length === $arity;
      } else {
        tmp = false;
      }
      return tmp;
    };
  }
  function PrimitiveClasses() {
    PrimitiveClasses$instance = this;
    var tmp = Object;
    this.anyClass = new PrimitiveKClassImpl(tmp, 'Any', PrimitiveClasses$PrimitiveClasses$anyClass$lambda);
    var tmp_0 = Number;
    this.numberClass = new PrimitiveKClassImpl(tmp_0, 'Number', PrimitiveClasses$PrimitiveClasses$numberClass$lambda);
    this.nothingClass = NothingKClassImpl$getInstance();
    var tmp_1 = Boolean;
    this.booleanClass = new PrimitiveKClassImpl(tmp_1, 'Boolean', PrimitiveClasses$PrimitiveClasses$booleanClass$lambda);
    var tmp_2 = Number;
    this.byteClass = new PrimitiveKClassImpl(tmp_2, 'Byte', PrimitiveClasses$PrimitiveClasses$byteClass$lambda);
    var tmp_3 = Number;
    this.shortClass = new PrimitiveKClassImpl(tmp_3, 'Short', PrimitiveClasses$PrimitiveClasses$shortClass$lambda);
    var tmp_4 = Number;
    this.intClass = new PrimitiveKClassImpl(tmp_4, 'Int', PrimitiveClasses$PrimitiveClasses$intClass$lambda);
    var tmp_5 = Long;
    this.longClass = new PrimitiveKClassImpl(tmp_5, 'Long', PrimitiveClasses$PrimitiveClasses$longClass$lambda);
    var tmp_6 = Number;
    this.floatClass = new PrimitiveKClassImpl(tmp_6, 'Float', PrimitiveClasses$PrimitiveClasses$floatClass$lambda);
    var tmp_7 = Number;
    this.doubleClass = new PrimitiveKClassImpl(tmp_7, 'Double', PrimitiveClasses$PrimitiveClasses$doubleClass$lambda);
    var tmp_8 = Array;
    this.arrayClass = new PrimitiveKClassImpl(tmp_8, 'Array', PrimitiveClasses$PrimitiveClasses$arrayClass$lambda);
    var tmp_9 = String;
    this.stringClass = new PrimitiveKClassImpl(tmp_9, 'String', PrimitiveClasses$PrimitiveClasses$stringClass$lambda);
    var tmp_10 = Error;
    this.throwableClass = new PrimitiveKClassImpl(tmp_10, 'Throwable', PrimitiveClasses$PrimitiveClasses$throwableClass$lambda);
    var tmp_11 = Array;
    this.booleanArrayClass = new PrimitiveKClassImpl(tmp_11, 'BooleanArray', PrimitiveClasses$PrimitiveClasses$booleanArrayClass$lambda);
    var tmp_12 = Uint16Array;
    this.charArrayClass = new PrimitiveKClassImpl(tmp_12, 'CharArray', PrimitiveClasses$PrimitiveClasses$charArrayClass$lambda);
    var tmp_13 = Int8Array;
    this.byteArrayClass = new PrimitiveKClassImpl(tmp_13, 'ByteArray', PrimitiveClasses$PrimitiveClasses$byteArrayClass$lambda);
    var tmp_14 = Int16Array;
    this.shortArrayClass = new PrimitiveKClassImpl(tmp_14, 'ShortArray', PrimitiveClasses$PrimitiveClasses$shortArrayClass$lambda);
    var tmp_15 = Int32Array;
    this.intArrayClass = new PrimitiveKClassImpl(tmp_15, 'IntArray', PrimitiveClasses$PrimitiveClasses$intArrayClass$lambda);
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    var tmp_16 = typeof BigInt === 'undefined' ? VOID : BigInt;
    this.bigIntClass = new PrimitiveKClassImpl(tmp_16, 'BigInt', PrimitiveClasses$PrimitiveClasses$bigintClass$lambda);
    var tmp_17 = Array;
    this.longArrayClass = new PrimitiveKClassImpl(tmp_17, 'LongArray', PrimitiveClasses$PrimitiveClasses$longArrayClass$lambda);
    var tmp_18 = Float32Array;
    this.floatArrayClass = new PrimitiveKClassImpl(tmp_18, 'FloatArray', PrimitiveClasses$PrimitiveClasses$floatArrayClass$lambda);
    var tmp_19 = Float64Array;
    this.doubleArrayClass = new PrimitiveKClassImpl(tmp_19, 'DoubleArray', PrimitiveClasses$PrimitiveClasses$doubleArrayClass$lambda);
  }
  protoOf(PrimitiveClasses).r8 = function () {
    return this.anyClass;
  };
  protoOf(PrimitiveClasses).s8 = function () {
    return this.numberClass;
  };
  protoOf(PrimitiveClasses).t8 = function () {
    return this.nothingClass;
  };
  protoOf(PrimitiveClasses).u8 = function () {
    return this.booleanClass;
  };
  protoOf(PrimitiveClasses).v8 = function () {
    return this.byteClass;
  };
  protoOf(PrimitiveClasses).w8 = function () {
    return this.shortClass;
  };
  protoOf(PrimitiveClasses).x8 = function () {
    return this.intClass;
  };
  protoOf(PrimitiveClasses).y8 = function () {
    return this.longClass;
  };
  protoOf(PrimitiveClasses).z8 = function () {
    return this.floatClass;
  };
  protoOf(PrimitiveClasses).a9 = function () {
    return this.doubleClass;
  };
  protoOf(PrimitiveClasses).b9 = function () {
    return this.arrayClass;
  };
  protoOf(PrimitiveClasses).c9 = function () {
    return this.stringClass;
  };
  protoOf(PrimitiveClasses).d9 = function () {
    return this.throwableClass;
  };
  protoOf(PrimitiveClasses).e9 = function () {
    return this.booleanArrayClass;
  };
  protoOf(PrimitiveClasses).f9 = function () {
    return this.charArrayClass;
  };
  protoOf(PrimitiveClasses).g9 = function () {
    return this.byteArrayClass;
  };
  protoOf(PrimitiveClasses).h9 = function () {
    return this.shortArrayClass;
  };
  protoOf(PrimitiveClasses).i9 = function () {
    return this.intArrayClass;
  };
  protoOf(PrimitiveClasses).j9 = function () {
    return this.bigIntClass;
  };
  protoOf(PrimitiveClasses).k9 = function () {
    return this.longArrayClass;
  };
  protoOf(PrimitiveClasses).l9 = function () {
    return this.floatArrayClass;
  };
  protoOf(PrimitiveClasses).m9 = function () {
    return this.doubleArrayClass;
  };
  protoOf(PrimitiveClasses).functionClass = function (arity) {
    var tmp0_elvis_lhs = get_functionClasses()[arity];
    var tmp;
    if (tmp0_elvis_lhs == null) {
      // Inline function 'kotlin.run' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      var tmp_0 = Function;
      var tmp_1 = 'Function' + arity;
      var result = new PrimitiveKClassImpl(tmp_0, tmp_1, PrimitiveClasses$PrimitiveClasses$functionClass$lambda(arity));
      // Inline function 'kotlin.js.asDynamic' call
      get_functionClasses()[arity] = result;
      tmp = result;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  };
  var properties_initialized_primitives_kt_jle18u;
  function _init_properties_primitives_kt__3fums4() {
    var state = properties_initialized_primitives_kt_jle18u;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_primitives_kt_jle18u = 0;
    try {
      // Inline function 'kotlin.arrayOfNulls' call
      functionClasses = Array(0);
    } catch ($p) {
      var reason = $p;
      properties_initialized_primitives_kt_jle18u = 2;
      staticInitializationFailure(reason);
    }
  }
  function getKClass(jClass) {
    if (jClass === String) {
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      return PrimitiveClasses$getInstance().stringClass;
    }
    // Inline function 'kotlin.js.asDynamic' call
    var metadata = jClass.$metadata$;
    var tmp;
    if (metadata != null) {
      var tmp_0;
      if (metadata.$kClass$ == null) {
        var kClass = new SimpleKClassImpl(jClass);
        metadata.$kClass$ = kClass;
        tmp_0 = kClass;
      } else {
        tmp_0 = metadata.$kClass$;
      }
      tmp = tmp_0;
    } else {
      tmp = new SimpleKClassImpl(jClass);
    }
    return tmp;
  }
  function getKClassFromExpression(e) {
    switch (typeof e) {
      case 'string':
        var tmp = PrimitiveClasses$getInstance().stringClass;
        break;
      case 'number':
        var tmp_0;
        // Inline function 'kotlin.js.jsBitwiseOr' call

        // Inline function 'kotlin.js.asDynamic' call

        if ((e | 0) === e) {
          tmp_0 = PrimitiveClasses$getInstance().intClass;
        } else {
          tmp_0 = PrimitiveClasses$getInstance().doubleClass;
        }

        tmp = tmp_0;
        break;
      case 'bigint':
        tmp = false && BigInt.asIntN(64, e) === e ? PrimitiveClasses$getInstance().longClass : PrimitiveClasses$getInstance().bigIntClass;
        break;
      case 'boolean':
        tmp = PrimitiveClasses$getInstance().booleanClass;
        break;
      case 'function':
        // Inline function 'kotlin.js.asDynamic' call

        tmp = PrimitiveClasses$getInstance().functionClass(e.length);
        break;
      default:
        var tmp_1;
        if (isBooleanArray(e)) {
          tmp_1 = PrimitiveClasses$getInstance().booleanArrayClass;
        } else {
          if (isCharArray(e)) {
            tmp_1 = PrimitiveClasses$getInstance().charArrayClass;
          } else {
            if (isByteArray(e)) {
              tmp_1 = PrimitiveClasses$getInstance().byteArrayClass;
            } else {
              if (isShortArray(e)) {
                tmp_1 = PrimitiveClasses$getInstance().shortArrayClass;
              } else {
                if (isIntArray(e)) {
                  tmp_1 = PrimitiveClasses$getInstance().intArrayClass;
                } else {
                  if (isLongArray(e)) {
                    tmp_1 = PrimitiveClasses$getInstance().k9();
                  } else {
                    if (isFloatArray(e)) {
                      tmp_1 = PrimitiveClasses$getInstance().floatArrayClass;
                    } else {
                      if (isDoubleArray(e)) {
                        tmp_1 = PrimitiveClasses$getInstance().doubleArrayClass;
                      } else {
                        if (isInterface(e, KClass)) {
                          tmp_1 = getKClass(KClass);
                        } else {
                          if (isArray(e)) {
                            tmp_1 = PrimitiveClasses$getInstance().arrayClass;
                          } else {
                            var constructor = Object.getPrototypeOf(e).constructor;
                            var tmp_2;
                            if (constructor === Object) {
                              tmp_2 = PrimitiveClasses$getInstance().anyClass;
                            } else if (constructor === Error) {
                              tmp_2 = PrimitiveClasses$getInstance().throwableClass;
                            } else {
                              var jsClass = constructor;
                              tmp_2 = getKClass(jsClass);
                            }
                            tmp_1 = tmp_2;
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        tmp = tmp_1;
        break;
    }
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return tmp;
  }
  function findAssociatedObject(_this__u8e3s4, annotationClass) {
    var tmp;
    var tmp_0;
    if (_this__u8e3s4 instanceof KClassImpl) {
      tmp_0 = annotationClass instanceof KClassImpl;
    } else {
      tmp_0 = false;
    }
    if (tmp_0) {
      // Inline function 'kotlin.js.asDynamic' call
      var tmp$ret$0 = annotationClass.j8();
      var tmp0_elvis_lhs = getAssociatedObjectId(tmp$ret$0);
      var tmp_1;
      if (tmp0_elvis_lhs == null) {
        return null;
      } else {
        tmp_1 = tmp0_elvis_lhs;
      }
      var key = tmp_1;
      // Inline function 'kotlin.js.asDynamic' call
      var tmp1_safe_receiver = _this__u8e3s4.j8().$metadata$;
      var tmp2_elvis_lhs = tmp1_safe_receiver == null ? null : tmp1_safe_receiver.associatedObjects;
      var tmp_2;
      if (tmp2_elvis_lhs == null) {
        return null;
      } else {
        tmp_2 = tmp2_elvis_lhs;
      }
      var map = tmp_2;
      var tmp3_elvis_lhs = map[key];
      var tmp_3;
      if (tmp3_elvis_lhs == null) {
        return null;
      } else {
        tmp_3 = tmp3_elvis_lhs;
      }
      var factory = tmp_3;
      return factory();
    } else {
      tmp = null;
    }
    return tmp;
  }
  function getAssociatedObjectId(annotationClass) {
    var tmp0_safe_receiver = annotationClass.$metadata$;
    var tmp1_safe_receiver = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.associatedObjectKey;
    var tmp;
    if (tmp1_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.js.unsafeCast' call
      tmp = tmp1_safe_receiver;
    }
    return tmp;
  }
  function CharacterCodingException$CharacterCodingException_init_$Init$($this) {
    CharacterCodingException.call($this, null);
    return $this;
  }
  function CharacterCodingException$CharacterCodingException_init_$Create$() {
    var tmp = CharacterCodingException$CharacterCodingException_init_$Init$(objectCreate(protoOf(CharacterCodingException)));
    captureStack(tmp, CharacterCodingException$CharacterCodingException_init_$Create$);
    return tmp;
  }
  function CharacterCodingException(message) {
    Exception$Exception_init_$Init$_0(message, this);
    captureStack(this, CharacterCodingException);
  }
  function StringBuilder$StringBuilder_init_$Init$(capacity, $this) {
    StringBuilder$StringBuilder_init_$Init$_0($this);
    return $this;
  }
  function StringBuilder$StringBuilder_init_$Create$(capacity) {
    return StringBuilder$StringBuilder_init_$Init$(capacity, objectCreate(protoOf(StringBuilder)));
  }
  function StringBuilder$StringBuilder_init_$Init$_0($this) {
    StringBuilder.call($this, '');
    return $this;
  }
  function StringBuilder$StringBuilder_init_$Create$_0() {
    return StringBuilder$StringBuilder_init_$Init$_0(objectCreate(protoOf(StringBuilder)));
  }
  function StringBuilder(content) {
    this.p_1 = content;
  }
  protoOf(StringBuilder).a = function () {
    // Inline function 'kotlin.js.asDynamic' call
    return this.p_1.length;
  };
  protoOf(StringBuilder).b = function (index) {
    // Inline function 'kotlin.text.getOrElse' call
    var this_0 = this.p_1;
    var tmp;
    if (0 <= index ? index <= (charSequenceLength(this_0) - 1 | 0) : false) {
      tmp = charSequenceGet(this_0, index);
    } else {
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('index: ' + index + ', length: ' + this.a() + '}');
    }
    return tmp;
  };
  protoOf(StringBuilder).c = function (startIndex, endIndex) {
    return substring_0(this.p_1, startIndex, endIndex);
  };
  protoOf(StringBuilder).s = function (value) {
    this.p_1 = this.p_1 + toString(value);
    return this;
  };
  protoOf(StringBuilder).x = function (value) {
    this.p_1 = this.p_1 + toString_0(value);
    return this;
  };
  protoOf(StringBuilder).n9 = function (value, startIndex, endIndex) {
    return this.o9(value == null ? 'null' : value, startIndex, endIndex);
  };
  protoOf(StringBuilder).w = function (value) {
    this.p_1 = this.p_1 + toString_0(value);
    return this;
  };
  protoOf(StringBuilder).p9 = function (value) {
    return this.q(value.toString());
  };
  protoOf(StringBuilder).q9 = function (value) {
    return this.q(value.toString());
  };
  protoOf(StringBuilder).q = function (value) {
    this.p_1 = this.p_1 + (value == null ? 'null' : value);
    return this;
  };
  protoOf(StringBuilder).r9 = function (index, value) {
    AbstractList$Companion$instance.k4(index, this.a());
    this.p_1 = substring_0(this.p_1, 0, index) + toString(value) + substring(this.p_1, index);
    return this;
  };
  protoOf(StringBuilder).s9 = function (newLength) {
    if (newLength < 0) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Negative new length: ' + newLength + '.');
    }
    if (newLength <= this.a()) {
      this.p_1 = substring_0(this.p_1, 0, newLength);
    } else {
      var inductionVariable = this.a();
      if (inductionVariable < newLength)
        do {
          var i = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          this.p_1 = this.p_1 + toString(Char$__init__impl__fq95zl(0));
        }
         while (inductionVariable < newLength);
    }
  };
  protoOf(StringBuilder).toString = function () {
    return this.p_1;
  };
  protoOf(StringBuilder).t9 = function () {
    this.p_1 = '';
    return this;
  };
  protoOf(StringBuilder).u9 = function (index) {
    AbstractList$Companion$instance.j4(index, this.a());
    this.p_1 = substring_0(this.p_1, 0, index) + substring(this.p_1, index + 1 | 0);
    return this;
  };
  protoOf(StringBuilder).o9 = function (value, startIndex, endIndex) {
    var stringCsq = toString_1(value);
    AbstractList$Companion$instance.v9(startIndex, endIndex, stringCsq.length);
    this.p_1 = this.p_1 + substring_0(stringCsq, startIndex, endIndex);
    return this;
  };
  function uppercaseChar(_this__u8e3s4) {
    // Inline function 'kotlin.text.uppercase' call
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    var uppercase = toString(_this__u8e3s4).toUpperCase();
    return uppercase.length > 1 ? _this__u8e3s4 : charCodeAt(uppercase, 0);
  }
  function toDouble(_this__u8e3s4) {
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.also' call
    var this_0 = +_this__u8e3s4;
    if (isNaN_0(this_0) && !isNaN_1(_this__u8e3s4) || (this_0 === 0.0 && isBlank(_this__u8e3s4))) {
      numberFormatError(_this__u8e3s4);
    }
    return this_0;
  }
  function checkRadix(radix) {
    if (!(2 <= radix ? radix <= 36 : false)) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('radix ' + radix + ' was not in valid range 2..36');
    }
    return radix;
  }
  function digitOf(char, radix) {
    var tmp;
    if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(48)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(57)) <= 0) {
      tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(48));
    } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(90)) <= 0) {
      tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(65)) + 10 | 0;
    } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(97)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(122)) <= 0) {
      tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(97)) + 10 | 0;
    } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(128)) < 0) {
      tmp = -1;
    } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65313)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65338)) <= 0) {
      tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(65313)) + 10 | 0;
    } else if (Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65345)) >= 0 && Char$compareTo_impl_dm7mnv(char, Char$__init__impl__fq95zl(65370)) <= 0) {
      tmp = Char$minus_impl_uffpsb(char, Char$__init__impl__fq95zl(65345)) + 10 | 0;
    } else {
      // Inline function 'kotlin.code' call
      var tmp$ret$0 = Char$toInt_impl_972ymf(char);
      tmp = digitToIntImpl(tmp$ret$0);
    }
    // Inline function 'kotlin.let' call
    var it = tmp;
    return it >= radix ? -1 : it;
  }
  function isNaN_1(_this__u8e3s4) {
    // Inline function 'kotlin.text.lowercase' call
    // Inline function 'kotlin.js.asDynamic' call
    switch (_this__u8e3s4.toLowerCase()) {
      case 'nan':
      case '+nan':
      case '-nan':
        return true;
      default:
        return false;
    }
  }
  function toInt(_this__u8e3s4) {
    var tmp0_elvis_lhs = toIntOrNull(_this__u8e3s4);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      numberFormatError(_this__u8e3s4);
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function toDoubleOrNull(_this__u8e3s4) {
    // Inline function 'kotlin.js.asDynamic' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.takeIf' call
    var this_0 = +_this__u8e3s4;
    var tmp;
    if (!(isNaN_0(this_0) && !isNaN_1(_this__u8e3s4) || (this_0 === 0.0 && isBlank(_this__u8e3s4)))) {
      tmp = this_0;
    } else {
      tmp = null;
    }
    return tmp;
  }
  var STRING_CASE_INSENSITIVE_ORDER;
  function substring(_this__u8e3s4, startIndex) {
    _init_properties_stringJs_kt__bg7zye();
    // Inline function 'kotlin.js.asDynamic' call
    return _this__u8e3s4.substring(startIndex);
  }
  function substring_0(_this__u8e3s4, startIndex, endIndex) {
    _init_properties_stringJs_kt__bg7zye();
    // Inline function 'kotlin.js.asDynamic' call
    return _this__u8e3s4.substring(startIndex, endIndex);
  }
  function compareTo_0(_this__u8e3s4, other, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    _init_properties_stringJs_kt__bg7zye();
    if (ignoreCase) {
      var n1 = _this__u8e3s4.length;
      var n2 = other.length;
      // Inline function 'kotlin.comparisons.minOf' call
      var min = Math.min(n1, n2);
      if (min === 0)
        return n1 - n2 | 0;
      var inductionVariable = 0;
      if (inductionVariable < min)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          var thisChar = charCodeAt(_this__u8e3s4, index);
          var otherChar = charCodeAt(other, index);
          if (!(thisChar === otherChar)) {
            thisChar = uppercaseChar(thisChar);
            otherChar = uppercaseChar(otherChar);
            if (!(thisChar === otherChar)) {
              // Inline function 'kotlin.text.lowercaseChar' call
              // Inline function 'kotlin.text.lowercase' call
              var this_0 = thisChar;
              // Inline function 'kotlin.js.asDynamic' call
              // Inline function 'kotlin.js.unsafeCast' call
              var tmp$ret$2 = toString(this_0).toLowerCase();
              thisChar = charCodeAt(tmp$ret$2, 0);
              // Inline function 'kotlin.text.lowercaseChar' call
              // Inline function 'kotlin.text.lowercase' call
              var this_1 = otherChar;
              // Inline function 'kotlin.js.asDynamic' call
              // Inline function 'kotlin.js.unsafeCast' call
              var tmp$ret$6 = toString(this_1).toLowerCase();
              otherChar = charCodeAt(tmp$ret$6, 0);
              if (!(thisChar === otherChar)) {
                return Char$compareTo_impl_dm7mnv(thisChar, otherChar);
              }
            }
          }
        }
         while (inductionVariable < min);
      return n1 - n2 | 0;
    } else {
      return compareTo(_this__u8e3s4, other);
    }
  }
  function decodeToString(_this__u8e3s4) {
    _init_properties_stringJs_kt__bg7zye();
    return decodeUtf8(_this__u8e3s4, 0, _this__u8e3s4.length, false);
  }
  function sam$kotlin_Comparator$0(function_0) {
    this.w9_1 = function_0;
  }
  protoOf(sam$kotlin_Comparator$0).x9 = function (a, b) {
    return this.w9_1(a, b);
  };
  protoOf(sam$kotlin_Comparator$0).compare = function (a, b) {
    return this.x9(a, b);
  };
  protoOf(sam$kotlin_Comparator$0).v2 = function () {
    return this.w9_1;
  };
  protoOf(sam$kotlin_Comparator$0).equals = function (other) {
    var tmp;
    if (!(other == null) && isInterface(other, Comparator)) {
      var tmp_0;
      if (!(other == null) && isInterface(other, FunctionAdapter)) {
        tmp_0 = equals(this.v2(), other.v2());
      } else {
        tmp_0 = false;
      }
      tmp = tmp_0;
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(sam$kotlin_Comparator$0).hashCode = function () {
    return hashCode_0(this.v2());
  };
  function STRING_CASE_INSENSITIVE_ORDER$lambda(a, b) {
    _init_properties_stringJs_kt__bg7zye();
    return compareTo_0(a, b, true);
  }
  var properties_initialized_stringJs_kt_nta8o4;
  function _init_properties_stringJs_kt__bg7zye() {
    var state = properties_initialized_stringJs_kt_nta8o4;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_stringJs_kt_nta8o4 = 0;
    try {
      var tmp = STRING_CASE_INSENSITIVE_ORDER$lambda;
      STRING_CASE_INSENSITIVE_ORDER = new sam$kotlin_Comparator$0(tmp);
    } catch ($p) {
      var reason = $p;
      properties_initialized_stringJs_kt_nta8o4 = 2;
      staticInitializationFailure(reason);
    }
  }
  function regionMatches(_this__u8e3s4, thisOffset, other, otherOffset, length, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    return regionMatchesImpl(_this__u8e3s4, thisOffset, other, otherOffset, length, ignoreCase);
  }
  function startsWith(_this__u8e3s4, prefix, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    if (!ignoreCase) {
      // Inline function 'kotlin.text.nativeStartsWith' call
      // Inline function 'kotlin.js.asDynamic' call
      return _this__u8e3s4.startsWith(prefix, 0);
    } else
      return regionMatches(_this__u8e3s4, 0, prefix, 0, prefix.length, ignoreCase);
  }
  function equals_0(_this__u8e3s4, other, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    if (_this__u8e3s4 == null)
      return other == null;
    if (other == null)
      return false;
    if (!ignoreCase)
      return _this__u8e3s4 == other;
    if (!(_this__u8e3s4.length === other.length))
      return false;
    var inductionVariable = 0;
    var last = _this__u8e3s4.length;
    if (inductionVariable < last)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var thisChar = charCodeAt(_this__u8e3s4, index);
        var otherChar = charCodeAt(other, index);
        if (!equals_1(thisChar, otherChar, ignoreCase)) {
          return false;
        }
      }
       while (inductionVariable < last);
    return true;
  }
  function endsWith(_this__u8e3s4, suffix, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    if (!ignoreCase) {
      // Inline function 'kotlin.text.nativeEndsWith' call
      // Inline function 'kotlin.js.asDynamic' call
      return _this__u8e3s4.endsWith(suffix);
    } else
      return regionMatches(_this__u8e3s4, _this__u8e3s4.length - suffix.length | 0, suffix, 0, suffix.length, ignoreCase);
  }
  var REPLACEMENT_BYTE_SEQUENCE;
  function decodeUtf8(bytes, startIndex, endIndex, throwOnMalformed) {
    _init_properties_utf8Encoding_kt__9thjs4();
    // Inline function 'kotlin.require' call
    // Inline function 'kotlin.require' call
    if (!(startIndex >= 0 && endIndex <= bytes.length && startIndex <= endIndex)) {
      var message = 'Failed requirement.';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
    var byteIndex = startIndex;
    var stringBuilder = StringBuilder$StringBuilder_init_$Create$_0();
    while (byteIndex < endIndex) {
      var _unary__edvuaz = byteIndex;
      byteIndex = _unary__edvuaz + 1 | 0;
      var byte = bytes[_unary__edvuaz];
      if (byte >= 0)
        stringBuilder.s(numberToChar(byte));
      else if (byte >> 5 === -2) {
        var code = codePointFrom2(bytes, byte, byteIndex, endIndex, throwOnMalformed);
        if (code <= 0) {
          stringBuilder.s(Char$__init__impl__fq95zl(65533));
          byteIndex = byteIndex + (-code | 0) | 0;
        } else {
          stringBuilder.s(numberToChar(code));
          byteIndex = byteIndex + 1 | 0;
        }
      } else if (byte >> 4 === -2) {
        var code_0 = codePointFrom3(bytes, byte, byteIndex, endIndex, throwOnMalformed);
        if (code_0 <= 0) {
          stringBuilder.s(Char$__init__impl__fq95zl(65533));
          byteIndex = byteIndex + (-code_0 | 0) | 0;
        } else {
          stringBuilder.s(numberToChar(code_0));
          byteIndex = byteIndex + 2 | 0;
        }
      } else if (byte >> 3 === -2) {
        var code_1 = codePointFrom4(bytes, byte, byteIndex, endIndex, throwOnMalformed);
        if (code_1 <= 0) {
          stringBuilder.s(Char$__init__impl__fq95zl(65533));
          byteIndex = byteIndex + (-code_1 | 0) | 0;
        } else {
          var high = (code_1 - 65536 | 0) >> 10 | 55296;
          var low = code_1 & 1023 | 56320;
          stringBuilder.s(numberToChar(high));
          stringBuilder.s(numberToChar(low));
          byteIndex = byteIndex + 3 | 0;
        }
      } else {
        malformed(0, byteIndex, throwOnMalformed);
        stringBuilder.s(Char$__init__impl__fq95zl(65533));
      }
    }
    return stringBuilder.toString();
  }
  function codePointFrom2(bytes, byte1, index, endIndex, throwOnMalformed) {
    _init_properties_utf8Encoding_kt__9thjs4();
    if ((byte1 & 30) === 0 || index >= endIndex) {
      return malformed(0, index, throwOnMalformed);
    }
    var byte2 = bytes[index];
    if (!((byte2 & 192) === 128)) {
      return malformed(0, index, throwOnMalformed);
    }
    return byte1 << 6 ^ byte2 ^ 3968;
  }
  function codePointFrom3(bytes, byte1, index, endIndex, throwOnMalformed) {
    _init_properties_utf8Encoding_kt__9thjs4();
    if (index >= endIndex) {
      return malformed(0, index, throwOnMalformed);
    }
    var byte2 = bytes[index];
    if ((byte1 & 15) === 0) {
      if (!((byte2 & 224) === 160)) {
        return malformed(0, index, throwOnMalformed);
      }
    } else if ((byte1 & 15) === 13) {
      if (!((byte2 & 224) === 128)) {
        return malformed(0, index, throwOnMalformed);
      }
    } else if (!((byte2 & 192) === 128)) {
      return malformed(0, index, throwOnMalformed);
    }
    if ((index + 1 | 0) === endIndex) {
      return malformed(1, index, throwOnMalformed);
    }
    var byte3 = bytes[index + 1 | 0];
    if (!((byte3 & 192) === 128)) {
      return malformed(1, index, throwOnMalformed);
    }
    return byte1 << 12 ^ byte2 << 6 ^ byte3 ^ -123008;
  }
  function codePointFrom4(bytes, byte1, index, endIndex, throwOnMalformed) {
    _init_properties_utf8Encoding_kt__9thjs4();
    if (index >= endIndex) {
      return malformed(0, index, throwOnMalformed);
    }
    var byte2 = bytes[index];
    if ((byte1 & 15) === 0) {
      if ((byte2 & 240) <= 128) {
        return malformed(0, index, throwOnMalformed);
      }
    } else if ((byte1 & 15) === 4) {
      if (!((byte2 & 240) === 128)) {
        return malformed(0, index, throwOnMalformed);
      }
    } else if ((byte1 & 15) > 4) {
      return malformed(0, index, throwOnMalformed);
    }
    if (!((byte2 & 192) === 128)) {
      return malformed(0, index, throwOnMalformed);
    }
    if ((index + 1 | 0) === endIndex) {
      return malformed(1, index, throwOnMalformed);
    }
    var byte3 = bytes[index + 1 | 0];
    if (!((byte3 & 192) === 128)) {
      return malformed(1, index, throwOnMalformed);
    }
    if ((index + 2 | 0) === endIndex) {
      return malformed(2, index, throwOnMalformed);
    }
    var byte4 = bytes[index + 2 | 0];
    if (!((byte4 & 192) === 128)) {
      return malformed(2, index, throwOnMalformed);
    }
    return byte1 << 18 ^ byte2 << 12 ^ byte3 << 6 ^ byte4 ^ 3678080;
  }
  function malformed(size, index, throwOnMalformed) {
    _init_properties_utf8Encoding_kt__9thjs4();
    if (throwOnMalformed)
      throw new CharacterCodingException('Malformed sequence starting at ' + (index - 1 | 0));
    return -size | 0;
  }
  var properties_initialized_utf8Encoding_kt_eee1vq;
  function _init_properties_utf8Encoding_kt__9thjs4() {
    var state = properties_initialized_utf8Encoding_kt_eee1vq;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_utf8Encoding_kt_eee1vq = 0;
    try {
      // Inline function 'kotlin.byteArrayOf' call
      REPLACEMENT_BYTE_SEQUENCE = new Int8Array([-17, -65, -67]);
    } catch ($p) {
      var reason = $p;
      properties_initialized_utf8Encoding_kt_eee1vq = 2;
      staticInitializationFailure(reason);
    }
  }
  var DurationUnit$static_init_state;
  function DurationUnit$static_init() {
    var state = DurationUnit$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(DurationUnit);
    }
    DurationUnit$static_init_state = 0;
    try {
      DurationUnit$NANOSECONDS$instance = new DurationUnit('NANOSECONDS', 0, 1.0);
      DurationUnit$MICROSECONDS$instance = new DurationUnit('MICROSECONDS', 1, 1000.0);
      DurationUnit$MILLISECONDS$instance = new DurationUnit('MILLISECONDS', 2, 1000000.0);
      DurationUnit$SECONDS$instance = new DurationUnit('SECONDS', 3, 1.0E9);
      DurationUnit$MINUTES$instance = new DurationUnit('MINUTES', 4, 6.0E10);
      DurationUnit$HOURS$instance = new DurationUnit('HOURS', 5, 3.6E12);
      DurationUnit$DAYS$instance = new DurationUnit('DAYS', 6, 8.64E13);
    } catch ($p) {
      var reason = $p;
      DurationUnit$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var DurationUnit$NANOSECONDS$instance;
  var DurationUnit$MICROSECONDS$instance;
  var DurationUnit$MILLISECONDS$instance;
  var DurationUnit$SECONDS$instance;
  var DurationUnit$MINUTES$instance;
  var DurationUnit$HOURS$instance;
  var DurationUnit$DAYS$instance;
  function DurationUnit$NANOSECONDS$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$NANOSECONDS$instance;
  }
  function DurationUnit$MICROSECONDS$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$MICROSECONDS$instance;
  }
  function DurationUnit$MILLISECONDS$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$MILLISECONDS$instance;
  }
  function DurationUnit$SECONDS$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$SECONDS$instance;
  }
  function DurationUnit$MINUTES$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$MINUTES$instance;
  }
  function DurationUnit$HOURS$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$HOURS$instance;
  }
  function DurationUnit$DAYS$getInstance() {
    DurationUnit$static_init();
    return DurationUnit$DAYS$instance;
  }
  function DurationUnit(name, ordinal, scale) {
    Enum.call(this, name, ordinal);
    this.aa_1 = scale;
  }
  function convertDurationUnit(value, sourceUnit, targetUnit) {
    var sourceCompareTarget = compareTo(sourceUnit.aa_1, targetUnit.aa_1);
    var tmp;
    if (sourceCompareTarget > 0) {
      var scale = numberToLong(sourceUnit.aa_1 / targetUnit.aa_1);
      var result = multiply(value, scale);
      tmp = equalsLong(divide(result, scale), value) ? result : compare(value, new Long(0, 0)) > 0 ? new Long(-1, 2147483647) : new Long(0, -2147483648);
    } else if (sourceCompareTarget < 0) {
      tmp = divide(value, numberToLong(targetUnit.aa_1 / sourceUnit.aa_1));
    } else {
      tmp = value;
    }
    return tmp;
  }
  function convertDurationUnitOverflow(value, sourceUnit, targetUnit) {
    var sourceCompareTarget = compareTo(sourceUnit.aa_1, targetUnit.aa_1);
    return sourceCompareTarget > 0 ? multiply(value, numberToLong(sourceUnit.aa_1 / targetUnit.aa_1)) : sourceCompareTarget < 0 ? divide(value, numberToLong(targetUnit.aa_1 / sourceUnit.aa_1)) : value;
  }
  function formatBytesInto(_this__u8e3s4, dst, dstOffset, startIndex, endIndex) {
    var dstIndex = dstOffset;
    if (startIndex < 4) {
      dstIndex = formatBytesInto_0(_this__u8e3s4.t2_1, dst, dstIndex, startIndex, coerceAtMost(endIndex, 4));
    }
    if (endIndex > 4) {
      formatBytesInto_0(_this__u8e3s4.s2_1, dst, dstIndex, coerceAtLeast(startIndex - 4 | 0, 0), endIndex - 4 | 0);
    }
  }
  function uuidParseHexDash(hexDashString) {
    // Inline function 'kotlin.uuid.uuidParseHexDash' call
    var hexDigitExpectedMessage = 'a hexadecimal digit';
    // Inline function 'kotlin.text.parseHexToInt' call
    var result = 0;
    var inductionVariable = 0;
    if (inductionVariable < 8)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var tmp = result << 4;
        var tmp$ret$2;
        $l$block: {
          // Inline function 'kotlin.code' call
          var this_0 = charCodeAt(hexDashString, index);
          var code = Char$toInt_impl_972ymf(this_0);
          if ((code >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code] >= 0) {
            tmp$ret$2 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code];
            break $l$block;
          }
          uuidThrowUnexpectedCharacterException(hexDashString, hexDigitExpectedMessage, index);
        }
        result = tmp | tmp$ret$2;
      }
       while (inductionVariable < 8);
    var part1 = result;
    // Inline function 'kotlin.uuid.uuidCheckHyphenAt' call
    if (!(charCodeAt(hexDashString, 8) === Char$__init__impl__fq95zl(45))) {
      var errorDescription = "'-' (hyphen)";
      uuidThrowUnexpectedCharacterException(hexDashString, errorDescription, 8);
    }
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_0 = 0;
    var inductionVariable_0 = 9;
    if (inductionVariable_0 < 13)
      do {
        var index_0 = inductionVariable_0;
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        var tmp_0 = result_0 << 4;
        var tmp$ret$10;
        $l$block_0: {
          // Inline function 'kotlin.code' call
          var this_1 = charCodeAt(hexDashString, index_0);
          var code_0 = Char$toInt_impl_972ymf(this_1);
          if ((code_0 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_0] >= 0) {
            tmp$ret$10 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_0];
            break $l$block_0;
          }
          uuidThrowUnexpectedCharacterException(hexDashString, hexDigitExpectedMessage, index_0);
        }
        result_0 = tmp_0 | tmp$ret$10;
      }
       while (inductionVariable_0 < 13);
    var part2 = result_0;
    // Inline function 'kotlin.uuid.uuidCheckHyphenAt' call
    if (!(charCodeAt(hexDashString, 13) === Char$__init__impl__fq95zl(45))) {
      var errorDescription_0 = "'-' (hyphen)";
      uuidThrowUnexpectedCharacterException(hexDashString, errorDescription_0, 13);
    }
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_1 = 0;
    var inductionVariable_1 = 14;
    if (inductionVariable_1 < 18)
      do {
        var index_1 = inductionVariable_1;
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        var tmp_1 = result_1 << 4;
        var tmp$ret$18;
        $l$block_1: {
          // Inline function 'kotlin.code' call
          var this_2 = charCodeAt(hexDashString, index_1);
          var code_1 = Char$toInt_impl_972ymf(this_2);
          if ((code_1 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_1] >= 0) {
            tmp$ret$18 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_1];
            break $l$block_1;
          }
          uuidThrowUnexpectedCharacterException(hexDashString, hexDigitExpectedMessage, index_1);
        }
        result_1 = tmp_1 | tmp$ret$18;
      }
       while (inductionVariable_1 < 18);
    var part3 = result_1;
    // Inline function 'kotlin.uuid.uuidCheckHyphenAt' call
    if (!(charCodeAt(hexDashString, 18) === Char$__init__impl__fq95zl(45))) {
      var errorDescription_1 = "'-' (hyphen)";
      uuidThrowUnexpectedCharacterException(hexDashString, errorDescription_1, 18);
    }
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_2 = 0;
    var inductionVariable_2 = 19;
    if (inductionVariable_2 < 23)
      do {
        var index_2 = inductionVariable_2;
        inductionVariable_2 = inductionVariable_2 + 1 | 0;
        var tmp_2 = result_2 << 4;
        var tmp$ret$26;
        $l$block_2: {
          // Inline function 'kotlin.code' call
          var this_3 = charCodeAt(hexDashString, index_2);
          var code_2 = Char$toInt_impl_972ymf(this_3);
          if ((code_2 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_2] >= 0) {
            tmp$ret$26 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_2];
            break $l$block_2;
          }
          uuidThrowUnexpectedCharacterException(hexDashString, hexDigitExpectedMessage, index_2);
        }
        result_2 = tmp_2 | tmp$ret$26;
      }
       while (inductionVariable_2 < 23);
    var part4 = result_2;
    // Inline function 'kotlin.uuid.uuidCheckHyphenAt' call
    if (!(charCodeAt(hexDashString, 23) === Char$__init__impl__fq95zl(45))) {
      var errorDescription_2 = "'-' (hyphen)";
      uuidThrowUnexpectedCharacterException(hexDashString, errorDescription_2, 23);
    }
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_3 = 0;
    var inductionVariable_3 = 24;
    if (inductionVariable_3 < 28)
      do {
        var index_3 = inductionVariable_3;
        inductionVariable_3 = inductionVariable_3 + 1 | 0;
        var tmp_3 = result_3 << 4;
        var tmp$ret$34;
        $l$block_3: {
          // Inline function 'kotlin.code' call
          var this_4 = charCodeAt(hexDashString, index_3);
          var code_3 = Char$toInt_impl_972ymf(this_4);
          if ((code_3 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_3] >= 0) {
            tmp$ret$34 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_3];
            break $l$block_3;
          }
          uuidThrowUnexpectedCharacterException(hexDashString, hexDigitExpectedMessage, index_3);
        }
        result_3 = tmp_3 | tmp$ret$34;
      }
       while (inductionVariable_3 < 28);
    var part5a = result_3;
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_4 = 0;
    var inductionVariable_4 = 28;
    if (inductionVariable_4 < 36)
      do {
        var index_4 = inductionVariable_4;
        inductionVariable_4 = inductionVariable_4 + 1 | 0;
        var tmp_4 = result_4 << 4;
        var tmp$ret$40;
        $l$block_4: {
          // Inline function 'kotlin.code' call
          var this_5 = charCodeAt(hexDashString, index_4);
          var code_4 = Char$toInt_impl_972ymf(this_5);
          if ((code_4 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_4] >= 0) {
            tmp$ret$40 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_4];
            break $l$block_4;
          }
          uuidThrowUnexpectedCharacterException(hexDashString, hexDigitExpectedMessage, index_4);
        }
        result_4 = tmp_4 | tmp$ret$40;
      }
       while (inductionVariable_4 < 36);
    var part5b = result_4;
    var tmp0_low = part2 << 16 | part3;
    var msb = new Long(tmp0_low, part1);
    var tmp1_high = part4 << 16 | part5a;
    var lsb = new Long(part5b, tmp1_high);
    return Uuid$Companion$getInstance().ea(msb, lsb);
  }
  function uuidParseHex(hexString) {
    // Inline function 'kotlin.uuid.uuidParseHex' call
    // Inline function 'kotlin.text.parseHexToInt' call
    var result = 0;
    var inductionVariable = 0;
    if (inductionVariable < 8)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var tmp = result << 4;
        var tmp$ret$2;
        $l$block: {
          // Inline function 'kotlin.code' call
          var this_0 = charCodeAt(hexString, index);
          var code = Char$toInt_impl_972ymf(this_0);
          if ((code >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code] >= 0) {
            tmp$ret$2 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code];
            break $l$block;
          }
          var errorDescription = 'a hexadecimal digit';
          uuidThrowUnexpectedCharacterException(hexString, errorDescription, index);
        }
        result = tmp | tmp$ret$2;
      }
       while (inductionVariable < 8);
    var tmp0_high = result;
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_0 = 0;
    var inductionVariable_0 = 8;
    if (inductionVariable_0 < 16)
      do {
        var index_0 = inductionVariable_0;
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        var tmp_0 = result_0 << 4;
        var tmp$ret$8;
        $l$block_0: {
          // Inline function 'kotlin.code' call
          var this_1 = charCodeAt(hexString, index_0);
          var code_0 = Char$toInt_impl_972ymf(this_1);
          if ((code_0 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_0] >= 0) {
            tmp$ret$8 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_0];
            break $l$block_0;
          }
          var errorDescription_0 = 'a hexadecimal digit';
          uuidThrowUnexpectedCharacterException(hexString, errorDescription_0, index_0);
        }
        result_0 = tmp_0 | tmp$ret$8;
      }
       while (inductionVariable_0 < 16);
    var tmp1_low = result_0;
    var msb = new Long(tmp1_low, tmp0_high);
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_1 = 0;
    var inductionVariable_1 = 16;
    if (inductionVariable_1 < 24)
      do {
        var index_1 = inductionVariable_1;
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        var tmp_1 = result_1 << 4;
        var tmp$ret$14;
        $l$block_1: {
          // Inline function 'kotlin.code' call
          var this_2 = charCodeAt(hexString, index_1);
          var code_1 = Char$toInt_impl_972ymf(this_2);
          if ((code_1 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_1] >= 0) {
            tmp$ret$14 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_1];
            break $l$block_1;
          }
          var errorDescription_1 = 'a hexadecimal digit';
          uuidThrowUnexpectedCharacterException(hexString, errorDescription_1, index_1);
        }
        result_1 = tmp_1 | tmp$ret$14;
      }
       while (inductionVariable_1 < 24);
    var tmp2_high = result_1;
    // Inline function 'kotlin.text.parseHexToInt' call
    var result_2 = 0;
    var inductionVariable_2 = 24;
    if (inductionVariable_2 < 32)
      do {
        var index_2 = inductionVariable_2;
        inductionVariable_2 = inductionVariable_2 + 1 | 0;
        var tmp_2 = result_2 << 4;
        var tmp$ret$20;
        $l$block_2: {
          // Inline function 'kotlin.code' call
          var this_3 = charCodeAt(hexString, index_2);
          var code_2 = Char$toInt_impl_972ymf(this_3);
          if ((code_2 >>> 8 | 0) === 0 && access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_2] >= 0) {
            tmp$ret$20 = access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp()[code_2];
            break $l$block_2;
          }
          var errorDescription_2 = 'a hexadecimal digit';
          uuidThrowUnexpectedCharacterException(hexString, errorDescription_2, index_2);
        }
        result_2 = tmp_2 | tmp$ret$20;
      }
       while (inductionVariable_2 < 32);
    var tmp3_low = result_2;
    var lsb = new Long(tmp3_low, tmp2_high);
    return Uuid$Companion$getInstance().ea(msb, lsb);
  }
  function formatBytesInto_0(_this__u8e3s4, dst, dstOffset, startIndex, endIndex) {
    var dstIndex = dstOffset;
    var inductionVariable = 3 - startIndex | 0;
    var last = 4 - endIndex | 0;
    if (last <= inductionVariable)
      do {
        var reversedIndex = inductionVariable;
        inductionVariable = inductionVariable + -1 | 0;
        var shift = reversedIndex << 3;
        var byte = _this__u8e3s4 >> shift & 255;
        var byteDigits = get_BYTE_TO_LOWER_CASE_HEX_DIGITS()[byte];
        var _unary__edvuaz = dstIndex;
        dstIndex = _unary__edvuaz + 1 | 0;
        dst[_unary__edvuaz] = toByte(byteDigits >> 8);
        var _unary__edvuaz_0 = dstIndex;
        dstIndex = _unary__edvuaz_0 + 1 | 0;
        dst[_unary__edvuaz_0] = toByte(byteDigits);
      }
       while (!(reversedIndex === last));
    return dstIndex;
  }
  function AbstractCollection$AbstractCollection$toString$lambda(this$0) {
    return function (it) {
      return it === this$0 ? '(this Collection)' : toString_0(it);
    };
  }
  function AbstractCollection() {
  }
  protoOf(AbstractCollection).x1 = function (element) {
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.any' call
      var tmp;
      if (isInterface(this, Collection)) {
        tmp = this.r();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = false;
        break $l$block_0;
      }
      var _iterator__ex2g4s = this.t();
      while (_iterator__ex2g4s.u()) {
        var element_0 = _iterator__ex2g4s.v();
        if (equals(element_0, element)) {
          tmp$ret$0 = true;
          break $l$block_0;
        }
      }
      tmp$ret$0 = false;
    }
    return tmp$ret$0;
  };
  protoOf(AbstractCollection).y1 = function (elements) {
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.all' call
      var tmp;
      if (isInterface(elements, Collection)) {
        tmp = elements.r();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = true;
        break $l$block_0;
      }
      var _iterator__ex2g4s = elements.t();
      while (_iterator__ex2g4s.u()) {
        var element = _iterator__ex2g4s.v();
        if (!this.x1(element)) {
          tmp$ret$0 = false;
          break $l$block_0;
        }
      }
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  };
  protoOf(AbstractCollection).r = function () {
    return this.z() === 0;
  };
  protoOf(AbstractCollection).toString = function () {
    return joinToString_0(this, ', ', '[', ']', VOID, VOID, AbstractCollection$AbstractCollection$toString$lambda(this));
  };
  protoOf(AbstractCollection).toArray = function () {
    return collectionToArray(this);
  };
  var AbstractList$Companion$instance;
  function AbstractList$IteratorImpl($outer) {
    this.ga_1 = $outer;
    this.fa_1 = 0;
  }
  protoOf(AbstractList$IteratorImpl).u = function () {
    return this.fa_1 < this.ga_1.z();
  };
  protoOf(AbstractList$IteratorImpl).v = function () {
    if (!this.u())
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    var _unary__edvuaz = this.fa_1;
    this.fa_1 = _unary__edvuaz + 1 | 0;
    return this.ga_1.a1(_unary__edvuaz);
  };
  function AbstractList$Companion() {
    this.m3_1 = 2147483639;
  }
  protoOf(AbstractList$Companion).j4 = function (index, size) {
    if (index < 0 || index >= size) {
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('index: ' + index + ', size: ' + size);
    }
  };
  protoOf(AbstractList$Companion).k4 = function (index, size) {
    if (index < 0 || index > size) {
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('index: ' + index + ', size: ' + size);
    }
  };
  protoOf(AbstractList$Companion).n3 = function (fromIndex, toIndex, size) {
    if (fromIndex < 0 || toIndex > size) {
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('fromIndex: ' + fromIndex + ', toIndex: ' + toIndex + ', size: ' + size);
    }
    if (fromIndex > toIndex) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('fromIndex: ' + fromIndex + ' > toIndex: ' + toIndex);
    }
  };
  protoOf(AbstractList$Companion).v9 = function (startIndex, endIndex, size) {
    if (startIndex < 0 || endIndex > size) {
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0('startIndex: ' + startIndex + ', endIndex: ' + endIndex + ', size: ' + size);
    }
    if (startIndex > endIndex) {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('startIndex: ' + startIndex + ' > endIndex: ' + endIndex);
    }
  };
  protoOf(AbstractList$Companion).d6 = function (oldCapacity, minCapacity) {
    var newCapacity = oldCapacity + (oldCapacity >> 1) | 0;
    if ((newCapacity - minCapacity | 0) < 0)
      newCapacity = minCapacity;
    if ((newCapacity - 2147483639 | 0) > 0)
      newCapacity = minCapacity > 2147483639 ? 2147483647 : 2147483639;
    return newCapacity;
  };
  protoOf(AbstractList$Companion).w3 = function (c) {
    var hashCode = 1;
    var _iterator__ex2g4s = c.t();
    while (_iterator__ex2g4s.u()) {
      var e = _iterator__ex2g4s.v();
      var tmp1_elvis_lhs = e == null ? null : hashCode_0(e);
      hashCode = imul(31, hashCode) + (tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs) | 0;
    }
    return hashCode;
  };
  protoOf(AbstractList$Companion).v3 = function (c, other) {
    if (!(c.z() === other.z()))
      return false;
    var otherIterator = other.t();
    var _iterator__ex2g4s = c.t();
    while (_iterator__ex2g4s.u()) {
      var elem = _iterator__ex2g4s.v();
      var elemOther = otherIterator.v();
      if (!equals(elem, elemOther)) {
        return false;
      }
    }
    return true;
  };
  function AbstractList() {
    AbstractCollection.call(this);
  }
  protoOf(AbstractList).t = function () {
    return new AbstractList$IteratorImpl(this);
  };
  protoOf(AbstractList).equals = function (other) {
    if (other === this)
      return true;
    if (!(!(other == null) && isInterface(other, KtList)))
      return false;
    return AbstractList$Companion$instance.v3(this, other);
  };
  protoOf(AbstractList).hashCode = function () {
    return AbstractList$Companion$instance.w3(this);
  };
  var AbstractMap$Companion$instance;
  function AbstractMap$keys$1$iterator$1($entryIterator) {
    this.ha_1 = $entryIterator;
  }
  protoOf(AbstractMap$keys$1$iterator$1).u = function () {
    return this.ha_1.u();
  };
  protoOf(AbstractMap$keys$1$iterator$1).v = function () {
    return this.ha_1.v().z1();
  };
  function AbstractMap$values$1$iterator$1($entryIterator) {
    this.ia_1 = $entryIterator;
  }
  protoOf(AbstractMap$values$1$iterator$1).u = function () {
    return this.ia_1.u();
  };
  protoOf(AbstractMap$values$1$iterator$1).v = function () {
    return this.ia_1.v().a2();
  };
  function AbstractMap$toString($this, entry) {
    return AbstractMap$toString_0($this, entry.z1()) + '=' + AbstractMap$toString_0($this, entry.a2());
  }
  function AbstractMap$toString_0($this, o) {
    return o === $this ? '(this Map)' : toString_0(o);
  }
  function AbstractMap$implFindEntry($this, key) {
    var tmp0 = $this.g2();
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlin.collections.firstOrNull' call
      var _iterator__ex2g4s = tmp0.t();
      while (_iterator__ex2g4s.u()) {
        var element = _iterator__ex2g4s.v();
        if (equals(element.z1(), key)) {
          tmp$ret$0 = element;
          break $l$block;
        }
      }
      tmp$ret$0 = null;
    }
    return tmp$ret$0;
  }
  function AbstractMap$Companion() {
  }
  function AbstractMap$keys$1(this$0) {
    this.ja_1 = this$0;
    AbstractSet.call(this);
  }
  protoOf(AbstractMap$keys$1).u4 = function (element) {
    return this.ja_1.b2(element);
  };
  protoOf(AbstractMap$keys$1).x1 = function (element) {
    if (!true)
      return false;
    return this.u4(element);
  };
  protoOf(AbstractMap$keys$1).t = function () {
    var entryIterator = this.ja_1.g2().t();
    return new AbstractMap$keys$1$iterator$1(entryIterator);
  };
  protoOf(AbstractMap$keys$1).z = function () {
    return this.ja_1.z();
  };
  function AbstractMap$AbstractMap$toString$lambda(this$0) {
    return function (it) {
      return AbstractMap$toString(this$0, it);
    };
  }
  function AbstractMap$values$1(this$0) {
    this.ka_1 = this$0;
    AbstractCollection.call(this);
  }
  protoOf(AbstractMap$values$1).z4 = function (element) {
    return this.ka_1.c2(element);
  };
  protoOf(AbstractMap$values$1).x1 = function (element) {
    if (!true)
      return false;
    return this.z4(element);
  };
  protoOf(AbstractMap$values$1).t = function () {
    var entryIterator = this.ka_1.g2().t();
    return new AbstractMap$values$1$iterator$1(entryIterator);
  };
  protoOf(AbstractMap$values$1).z = function () {
    return this.ka_1.z();
  };
  function AbstractMap() {
    this.d4_1 = null;
    this.e4_1 = null;
  }
  protoOf(AbstractMap).b2 = function (key) {
    return !(AbstractMap$implFindEntry(this, key) == null);
  };
  protoOf(AbstractMap).c2 = function (value) {
    var tmp0 = this.g2();
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.any' call
      var tmp;
      if (isInterface(tmp0, Collection)) {
        tmp = tmp0.r();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = false;
        break $l$block_0;
      }
      var _iterator__ex2g4s = tmp0.t();
      while (_iterator__ex2g4s.u()) {
        var element = _iterator__ex2g4s.v();
        if (equals(element.a2(), value)) {
          tmp$ret$0 = true;
          break $l$block_0;
        }
      }
      tmp$ret$0 = false;
    }
    return tmp$ret$0;
  };
  protoOf(AbstractMap).f4 = function (entry) {
    if (!(!(entry == null) && isInterface(entry, Map$Entry)))
      return false;
    var key = entry.z1();
    var value = entry.a2();
    // Inline function 'kotlin.collections.get' call
    var ourValue = (isInterface(this, KtMap) ? this : THROW_CCE()).d2(key);
    if (!equals(value, ourValue)) {
      return false;
    }
    var tmp;
    if (ourValue == null) {
      // Inline function 'kotlin.collections.containsKey' call
      tmp = !(isInterface(this, KtMap) ? this : THROW_CCE()).b2(key);
    } else {
      tmp = false;
    }
    if (tmp) {
      return false;
    }
    return true;
  };
  protoOf(AbstractMap).equals = function (other) {
    if (other === this)
      return true;
    if (!(!(other == null) && isInterface(other, KtMap)))
      return false;
    if (!(this.z() === other.z()))
      return false;
    var tmp0 = other.g2();
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.all' call
      var tmp;
      if (isInterface(tmp0, Collection)) {
        tmp = tmp0.r();
      } else {
        tmp = false;
      }
      if (tmp) {
        tmp$ret$0 = true;
        break $l$block_0;
      }
      var _iterator__ex2g4s = tmp0.t();
      while (_iterator__ex2g4s.u()) {
        var element = _iterator__ex2g4s.v();
        if (!this.f4(element)) {
          tmp$ret$0 = false;
          break $l$block_0;
        }
      }
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  };
  protoOf(AbstractMap).d2 = function (key) {
    var tmp0_safe_receiver = AbstractMap$implFindEntry(this, key);
    return tmp0_safe_receiver == null ? null : tmp0_safe_receiver.a2();
  };
  protoOf(AbstractMap).hashCode = function () {
    return hashCode_0(this.g2());
  };
  protoOf(AbstractMap).r = function () {
    return this.z() === 0;
  };
  protoOf(AbstractMap).z = function () {
    return this.g2().z();
  };
  protoOf(AbstractMap).e2 = function () {
    if (this.d4_1 == null) {
      this.d4_1 = new AbstractMap$keys$1(this);
    }
    return ensureNotNull(this.d4_1);
  };
  protoOf(AbstractMap).toString = function () {
    var tmp = this.g2();
    return joinToString_0(tmp, ', ', '{', '}', VOID, VOID, AbstractMap$AbstractMap$toString$lambda(this));
  };
  protoOf(AbstractMap).f2 = function () {
    if (this.e4_1 == null) {
      this.e4_1 = new AbstractMap$values$1(this);
    }
    return ensureNotNull(this.e4_1);
  };
  var AbstractSet$Companion$instance;
  function AbstractSet$Companion() {
  }
  protoOf(AbstractSet$Companion).h4 = function (c) {
    var hashCode = 0;
    var _iterator__ex2g4s = c.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var tmp1_elvis_lhs = element == null ? null : hashCode_0(element);
      hashCode = hashCode + (tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs) | 0;
    }
    return hashCode;
  };
  protoOf(AbstractSet$Companion).g4 = function (c, other) {
    if (!(c.z() === other.z()))
      return false;
    return c.y1(other);
  };
  function AbstractSet() {
    AbstractCollection.call(this);
  }
  protoOf(AbstractSet).equals = function (other) {
    if (other === this)
      return true;
    if (!(!(other == null) && isInterface(other, KtSet)))
      return false;
    return AbstractSet$Companion$instance.g4(this, other);
  };
  protoOf(AbstractSet).hashCode = function () {
    return AbstractSet$Companion$instance.h4(this);
  };
  function get_lastIndex_2(_this__u8e3s4) {
    return _this__u8e3s4.z() - 1 | 0;
  }
  function throwIndexOverflow() {
    throw ArithmeticException$ArithmeticException_init_$Create$_0('Index overflow has happened.');
  }
  function collectionToArrayCommonImpl(collection) {
    if (collection.r()) {
      // Inline function 'kotlin.emptyArray' call
      return [];
    }
    // Inline function 'kotlin.arrayOfNulls' call
    var size = collection.z();
    var destination = Array(size);
    var iterator = collection.t();
    var index = 0;
    while (iterator.u()) {
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      destination[_unary__edvuaz] = iterator.v();
    }
    return destination;
  }
  function emptyList() {
    return EmptyList$getInstance();
  }
  var EmptyList$instance;
  function EmptyList$getInstance() {
    if (EmptyList$instance == null)
      new EmptyList();
    return EmptyList$instance;
  }
  function EmptyList() {
    EmptyList$instance = this;
    this.la_1 = new Long(-1478467534, -1720727600);
  }
  protoOf(EmptyList).equals = function (other) {
    var tmp;
    if (!(other == null) && isInterface(other, KtList)) {
      tmp = other.r();
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(EmptyList).hashCode = function () {
    return 1;
  };
  protoOf(EmptyList).toString = function () {
    return '[]';
  };
  protoOf(EmptyList).z = function () {
    return 0;
  };
  protoOf(EmptyList).r = function () {
    return true;
  };
  protoOf(EmptyList).a1 = function (index) {
    throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0("Empty list doesn't contain element at index " + index + '.');
  };
  protoOf(EmptyList).t = function () {
    return EmptyIterator$instance;
  };
  var EmptyIterator$instance;
  function EmptyIterator() {
  }
  protoOf(EmptyIterator).u = function () {
    return false;
  };
  protoOf(EmptyIterator).v = function () {
    throw NoSuchElementException$NoSuchElementException_init_$Create$();
  };
  function optimizeReadOnlyList(_this__u8e3s4) {
    switch (_this__u8e3s4.z()) {
      case 0:
        return emptyList();
      case 1:
        return listOf(_this__u8e3s4.a1(0));
      default:
        return _this__u8e3s4;
    }
  }
  function throwCountOverflow() {
    throw ArithmeticException$ArithmeticException_init_$Create$_0('Count overflow has happened.');
  }
  function IndexedValue(index, value) {
    this.ma_1 = index;
    this.na_1 = value;
  }
  protoOf(IndexedValue).toString = function () {
    return 'IndexedValue(' + 'index=' + this.ma_1 + ', ' + 'value=' + toString_0(this.na_1) + ')';
  };
  protoOf(IndexedValue).hashCode = function () {
    var result = this.ma_1;
    result = imul(result, 31) + (this.na_1 == null ? 0 : hashCode_0(this.na_1)) | 0;
    return result;
  };
  protoOf(IndexedValue).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof IndexedValue))
      return false;
    if (!(this.ma_1 === other.ma_1))
      return false;
    if (!equals(this.na_1, other.na_1))
      return false;
    return true;
  };
  function collectionSizeOrDefault(_this__u8e3s4, default_0) {
    var tmp;
    if (isInterface(_this__u8e3s4, Collection)) {
      tmp = _this__u8e3s4.z();
    } else {
      tmp = default_0;
    }
    return tmp;
  }
  function IndexingIterable(iteratorFactory) {
    this.oa_1 = iteratorFactory;
  }
  protoOf(IndexingIterable).t = function () {
    return new IndexingIterator(this.oa_1());
  };
  function IndexingIterator(iterator) {
    this.pa_1 = iterator;
    this.qa_1 = 0;
  }
  protoOf(IndexingIterator).u = function () {
    return this.pa_1.u();
  };
  protoOf(IndexingIterator).v = function () {
    var _unary__edvuaz = this.qa_1;
    this.qa_1 = _unary__edvuaz + 1 | 0;
    return new IndexedValue(checkIndexOverflow(_unary__edvuaz), this.pa_1.v());
  };
  function getOrImplicitDefault(_this__u8e3s4, key) {
    if (isInterface(_this__u8e3s4, MapWithDefault))
      return _this__u8e3s4.ra(key);
    var tmp$ret$0;
    $l$block_0: {
      // Inline function 'kotlin.collections.getOrElseIfMissing' call
      var value = _this__u8e3s4.d2(key);
      if (value == null && !_this__u8e3s4.b2(key)) {
        throw NoSuchElementException$NoSuchElementException_init_$Create$_0('Key ' + toString_0(key) + ' is missing in the map.');
      } else {
        tmp$ret$0 = value;
        break $l$block_0;
      }
    }
    return tmp$ret$0;
  }
  function MapWithDefault() {
  }
  function emptyMap() {
    var tmp = EmptyMap$getInstance();
    return isInterface(tmp, KtMap) ? tmp : THROW_CCE();
  }
  function mapOf_0(pairs) {
    return pairs.length > 0 ? toMap_0(pairs, LinkedHashMap$LinkedHashMap_init_$Create$_0(mapCapacity(pairs.length))) : emptyMap();
  }
  function getValue(_this__u8e3s4, key) {
    return getOrImplicitDefault(_this__u8e3s4, key);
  }
  function toMap(_this__u8e3s4) {
    if (isInterface(_this__u8e3s4, Collection)) {
      switch (_this__u8e3s4.z()) {
        case 0:
          var tmp = emptyMap();
          break;
        case 1:
          var tmp_0;
          if (isInterface(_this__u8e3s4, KtList)) {
            tmp_0 = _this__u8e3s4.a1(0);
          } else {
            tmp_0 = _this__u8e3s4.t().v();
          }

          tmp = mapOf(tmp_0);
          break;
        default:
          tmp = toMap_1(_this__u8e3s4, LinkedHashMap$LinkedHashMap_init_$Create$_0(mapCapacity(_this__u8e3s4.z())));
          break;
      }
      return tmp;
    }
    return optimizeReadOnlyMap(toMap_1(_this__u8e3s4, LinkedHashMap$LinkedHashMap_init_$Create$()));
  }
  var EmptyMap$instance;
  function EmptyMap$getInstance() {
    if (EmptyMap$instance == null)
      new EmptyMap();
    return EmptyMap$instance;
  }
  function EmptyMap() {
    EmptyMap$instance = this;
    this.sa_1 = new Long(-888910638, 1920087921);
  }
  protoOf(EmptyMap).equals = function (other) {
    var tmp;
    if (!(other == null) && isInterface(other, KtMap)) {
      tmp = other.r();
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(EmptyMap).hashCode = function () {
    return 0;
  };
  protoOf(EmptyMap).toString = function () {
    return '{}';
  };
  protoOf(EmptyMap).z = function () {
    return 0;
  };
  protoOf(EmptyMap).r = function () {
    return true;
  };
  protoOf(EmptyMap).ta = function (key) {
    return false;
  };
  protoOf(EmptyMap).b2 = function (key) {
    if (!true)
      return false;
    return this.ta(key);
  };
  protoOf(EmptyMap).ua = function (key) {
    return null;
  };
  protoOf(EmptyMap).d2 = function (key) {
    if (!true)
      return null;
    return this.ua(key);
  };
  protoOf(EmptyMap).g2 = function () {
    return EmptySet$getInstance();
  };
  protoOf(EmptyMap).e2 = function () {
    return EmptySet$getInstance();
  };
  protoOf(EmptyMap).f2 = function () {
    return EmptyList$getInstance();
  };
  function toMap_0(_this__u8e3s4, destination) {
    // Inline function 'kotlin.apply' call
    putAll(destination, _this__u8e3s4);
    return destination;
  }
  function toMap_1(_this__u8e3s4, destination) {
    // Inline function 'kotlin.apply' call
    putAll_0(destination, _this__u8e3s4);
    return destination;
  }
  function optimizeReadOnlyMap(_this__u8e3s4) {
    switch (_this__u8e3s4.z()) {
      case 0:
        var tmp = emptyMap();
        break;
      case 1:
        // Inline function 'kotlin.collections.toSingletonMapOrSelf' call

        tmp = _this__u8e3s4;
        break;
      default:
        tmp = _this__u8e3s4;
        break;
    }
    return tmp;
  }
  function putAll(_this__u8e3s4, pairs) {
    var inductionVariable = 0;
    var last = pairs.length;
    while (inductionVariable < last) {
      var _destruct__k2r9zo = pairs[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      var key = _destruct__k2r9zo.xa();
      var value = _destruct__k2r9zo.ya();
      _this__u8e3s4.j2(key, value);
    }
  }
  function putAll_0(_this__u8e3s4, pairs) {
    var _iterator__ex2g4s = pairs.t();
    while (_iterator__ex2g4s.u()) {
      var _destruct__k2r9zo = _iterator__ex2g4s.v();
      var key = _destruct__k2r9zo.xa();
      var value = _destruct__k2r9zo.ya();
      _this__u8e3s4.j2(key, value);
    }
  }
  function hashMapOf(pairs) {
    // Inline function 'kotlin.apply' call
    var this_0 = HashMap$HashMap_init_$Create$_0(mapCapacity(pairs.length));
    putAll(this_0, pairs);
    return this_0;
  }
  function addAll(_this__u8e3s4, elements) {
    return _this__u8e3s4.e1(asList(elements));
  }
  function addAll_0(_this__u8e3s4, elements) {
    if (isInterface(elements, Collection))
      return _this__u8e3s4.e1(elements);
    else {
      var result = false;
      var _iterator__ex2g4s = elements.t();
      while (_iterator__ex2g4s.u()) {
        var item = _iterator__ex2g4s.v();
        if (_this__u8e3s4.y(item))
          result = true;
      }
      return result;
    }
  }
  function removeLast(_this__u8e3s4) {
    var tmp;
    if (_this__u8e3s4.r()) {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0('List is empty.');
    } else {
      tmp = _this__u8e3s4.i2(get_lastIndex_2(_this__u8e3s4));
    }
    return tmp;
  }
  function IntIterator() {
  }
  protoOf(IntIterator).v = function () {
    return this.za();
  };
  function setOf_0(elements) {
    return toSet(elements);
  }
  var EmptySet$instance;
  function EmptySet$getInstance() {
    if (EmptySet$instance == null)
      new EmptySet();
    return EmptySet$instance;
  }
  function EmptySet() {
    EmptySet$instance = this;
    this.ab_1 = new Long(1993859828, 793161749);
  }
  protoOf(EmptySet).equals = function (other) {
    var tmp;
    if (!(other == null) && isInterface(other, KtSet)) {
      tmp = other.r();
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(EmptySet).hashCode = function () {
    return 0;
  };
  protoOf(EmptySet).toString = function () {
    return '[]';
  };
  protoOf(EmptySet).z = function () {
    return 0;
  };
  protoOf(EmptySet).r = function () {
    return true;
  };
  protoOf(EmptySet).bb = function (element) {
    return false;
  };
  protoOf(EmptySet).x1 = function (element) {
    if (!false)
      return false;
    var tmp = ensureNotNull(element);
    var tmp_0;
    if (false) {
      tmp_0 = tmp;
    } else {
      tmp_0 = THROW_CCE();
    }
    return this.bb(tmp_0);
  };
  protoOf(EmptySet).cb = function (elements) {
    return elements.r();
  };
  protoOf(EmptySet).y1 = function (elements) {
    return this.cb(elements);
  };
  protoOf(EmptySet).t = function () {
    return EmptyIterator$instance;
  };
  function emptySet() {
    return EmptySet$getInstance();
  }
  function optimizeReadOnlySet(_this__u8e3s4) {
    switch (_this__u8e3s4.z()) {
      case 0:
        return emptySet();
      case 1:
        return setOf(_this__u8e3s4.t().v());
      default:
        return _this__u8e3s4;
    }
  }
  function hashSetOf(elements) {
    return toCollection(elements, HashSet$HashSet_init_$Create$_1(mapCapacity(elements.length)));
  }
  function compareValues(a, b) {
    if (a == null)
      return b == null ? 0 : -1;
    if (b == null)
      return 1;
    var tmp = ensureNotNull(a);
    return compareTo(isComparable(tmp) ? tmp : THROW_CCE(), b);
  }
  function Continuation() {
  }
  var ContinuationInterceptor$Key$instance;
  function ContinuationInterceptor$Key() {
  }
  function ContinuationInterceptor() {
  }
  var EmptyCoroutineContext$instance;
  function EmptyCoroutineContext$getInstance() {
    if (EmptyCoroutineContext$instance == null)
      new EmptyCoroutineContext();
    return EmptyCoroutineContext$instance;
  }
  function EmptyCoroutineContext() {
    EmptyCoroutineContext$instance = this;
    this.db_1 = new Long(0, 0);
  }
  protoOf(EmptyCoroutineContext).y7 = function (key) {
    return null;
  };
  protoOf(EmptyCoroutineContext).hashCode = function () {
    return 0;
  };
  protoOf(EmptyCoroutineContext).toString = function () {
    return 'EmptyCoroutineContext';
  };
  function get_COROUTINE_SUSPENDED() {
    return CoroutineSingletons$COROUTINE_SUSPENDED$getInstance();
  }
  var CoroutineSingletons$static_init_state;
  function CoroutineSingletons$static_init() {
    var state = CoroutineSingletons$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(CoroutineSingletons);
    }
    CoroutineSingletons$static_init_state = 0;
    try {
      CoroutineSingletons$COROUTINE_SUSPENDED$instance = new CoroutineSingletons('COROUTINE_SUSPENDED', 0);
      CoroutineSingletons$UNDECIDED$instance = new CoroutineSingletons('UNDECIDED', 1);
      CoroutineSingletons$RESUMED$instance = new CoroutineSingletons('RESUMED', 2);
    } catch ($p) {
      var reason = $p;
      CoroutineSingletons$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var CoroutineSingletons$COROUTINE_SUSPENDED$instance;
  var CoroutineSingletons$UNDECIDED$instance;
  var CoroutineSingletons$RESUMED$instance;
  function CoroutineSingletons$COROUTINE_SUSPENDED$getInstance() {
    CoroutineSingletons$static_init();
    return CoroutineSingletons$COROUTINE_SUSPENDED$instance;
  }
  function CoroutineSingletons(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  var EnumEntriesList$static_init_state;
  function EnumEntriesList$static_init() {
    var state = EnumEntriesList$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(EnumEntriesList);
    }
    EnumEntriesList$static_init_state = 0;
  }
  function EnumEntriesList(entries) {
    EnumEntriesList$static_init();
    AbstractList.call(this);
    this.eb_1 = entries;
  }
  protoOf(EnumEntriesList).z = function () {
    return this.eb_1.length;
  };
  protoOf(EnumEntriesList).a1 = function (index) {
    AbstractList$Companion$instance.j4(index, this.eb_1.length);
    return this.eb_1[index];
  };
  protoOf(EnumEntriesList).fb = function (element) {
    if (element === null)
      return false;
    var target = getOrNull(this.eb_1, element.m2_1);
    return target === element;
  };
  protoOf(EnumEntriesList).x1 = function (element) {
    if (!(!(element == null) && element instanceof Enum))
      return false;
    var tmp = ensureNotNull(element);
    return this.fb(tmp instanceof Enum ? tmp : THROW_CCE());
  };
  function enumEntries(entries) {
    return new EnumEntriesList(entries);
  }
  function getProgressionLastElement(start, end, step) {
    var tmp;
    if (step > 0) {
      tmp = start >= end ? end : end - differenceModulo(end, start, step) | 0;
    } else if (step < 0) {
      tmp = start <= end ? end : end + differenceModulo(start, end, -step | 0) | 0;
    } else {
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step is zero.');
    }
    return tmp;
  }
  function differenceModulo(a, b, c) {
    return mod(mod(a, c) - mod(b, c) | 0, c);
  }
  function mod(a, b) {
    var mod = a % b | 0;
    return mod >= 0 ? mod : mod + b | 0;
  }
  var IntRange$Companion$instance;
  function IntRange$Companion$getInstance() {
    IntRange$static_init();
    return IntRange$Companion$instance;
  }
  var IntRange$static_init_state;
  function IntRange$static_init() {
    var state = IntRange$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(IntRange);
    }
    IntRange$static_init_state = 0;
    try {
      if (IntRange$Companion$instance == null)
        new IntRange$Companion();
    } catch ($p) {
      var reason = $p;
      IntRange$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function IntRange$Companion() {
    IntRange$Companion$instance = this;
    this.f1_1 = new IntRange(1, 0);
  }
  function IntRange(start, endInclusive) {
    IntRange$Companion$getInstance();
    IntRange$static_init();
    IntProgression.call(this, start, endInclusive, 1);
  }
  protoOf(IntRange).jb = function () {
    return this.h1_1;
  };
  protoOf(IntRange).kb = function () {
    return this.i1_1;
  };
  protoOf(IntRange).lb = function (value) {
    return this.h1_1 <= value && value <= this.i1_1;
  };
  protoOf(IntRange).k1 = function (value) {
    return this.lb(typeof value === 'number' ? value : THROW_CCE());
  };
  protoOf(IntRange).r = function () {
    return this.h1_1 > this.i1_1;
  };
  protoOf(IntRange).equals = function (other) {
    return protoOf(IntProgression).equals.call(this, other);
  };
  protoOf(IntRange).hashCode = function () {
    return protoOf(IntProgression).hashCode.call(this);
  };
  protoOf(IntRange).toString = function () {
    return '' + this.h1_1 + '..' + this.i1_1;
  };
  function IntProgressionIterator(first, last, step) {
    IntIterator.call(this);
    this.mb_1 = step;
    this.nb_1 = last;
    this.ob_1 = this.mb_1 > 0 ? first <= last : first >= last;
    this.pb_1 = this.ob_1 ? first : this.nb_1;
  }
  protoOf(IntProgressionIterator).u = function () {
    return this.ob_1;
  };
  protoOf(IntProgressionIterator).za = function () {
    var value = this.pb_1;
    if (value === this.nb_1) {
      if (!this.ob_1)
        throw NoSuchElementException$NoSuchElementException_init_$Create$();
      this.ob_1 = false;
    } else {
      this.pb_1 = this.pb_1 + this.mb_1 | 0;
    }
    return value;
  };
  var IntProgression$Companion$instance;
  function IntProgression$Companion() {
  }
  protoOf(IntProgression$Companion).g1 = function (rangeStart, rangeEnd, step) {
    return new IntProgression(rangeStart, rangeEnd, step);
  };
  function IntProgression(start, endInclusive, step) {
    if (step === 0)
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step must be non-zero.');
    if (step === -2147483648)
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step must be greater than Int.MIN_VALUE to avoid overflow on negation.');
    this.h1_1 = start;
    this.i1_1 = getProgressionLastElement(start, endInclusive, step);
    this.j1_1 = step;
  }
  protoOf(IntProgression).t = function () {
    return new IntProgressionIterator(this.h1_1, this.i1_1, this.j1_1);
  };
  protoOf(IntProgression).r = function () {
    return this.j1_1 > 0 ? this.h1_1 > this.i1_1 : this.h1_1 < this.i1_1;
  };
  protoOf(IntProgression).equals = function (other) {
    var tmp;
    if (other instanceof IntProgression) {
      tmp = this.r() && other.r() || (this.h1_1 === other.h1_1 && this.i1_1 === other.i1_1 && this.j1_1 === other.j1_1);
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(IntProgression).hashCode = function () {
    return this.r() ? -1 : imul(31, imul(31, this.h1_1) + this.i1_1 | 0) + this.j1_1 | 0;
  };
  protoOf(IntProgression).toString = function () {
    return this.j1_1 > 0 ? '' + this.h1_1 + '..' + this.i1_1 + ' step ' + this.j1_1 : '' + this.h1_1 + ' downTo ' + this.i1_1 + ' step ' + (-this.j1_1 | 0);
  };
  function ClosedRange() {
  }
  function checkStepIsPositive(isPositive, step) {
    if (!isPositive)
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Step must be positive, was: ' + toString_1(step) + '.');
  }
  function KTypeParameter() {
  }
  function appendElement(_this__u8e3s4, element, transform) {
    if (!(transform == null))
      _this__u8e3s4.x(transform(element));
    else {
      if (element == null || isCharSequence(element))
        _this__u8e3s4.x(element);
      else {
        if (element instanceof Char)
          _this__u8e3s4.s(element.l1_1);
        else {
          _this__u8e3s4.x(toString_1(element));
        }
      }
    }
  }
  function equals_1(_this__u8e3s4, other, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    if (_this__u8e3s4 === other)
      return true;
    if (!ignoreCase)
      return false;
    var thisUpper = uppercaseChar(_this__u8e3s4);
    var otherUpper = uppercaseChar(other);
    var tmp;
    if (thisUpper === otherUpper) {
      tmp = true;
    } else {
      // Inline function 'kotlin.text.lowercaseChar' call
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.unsafeCast' call
      var tmp$ret$1 = toString(thisUpper).toLowerCase();
      var tmp_0 = charCodeAt(tmp$ret$1, 0);
      // Inline function 'kotlin.text.lowercaseChar' call
      // Inline function 'kotlin.text.lowercase' call
      // Inline function 'kotlin.js.asDynamic' call
      // Inline function 'kotlin.js.unsafeCast' call
      var tmp$ret$5 = toString(otherUpper).toLowerCase();
      tmp = tmp_0 === charCodeAt(tmp$ret$5, 0);
    }
    return tmp;
  }
  function get_BYTE_TO_LOWER_CASE_HEX_DIGITS() {
    _init_properties_HexExtensions_kt__wu8rc3();
    return BYTE_TO_LOWER_CASE_HEX_DIGITS;
  }
  var BYTE_TO_LOWER_CASE_HEX_DIGITS;
  var BYTE_TO_UPPER_CASE_HEX_DIGITS;
  function get_HEX_DIGITS_TO_DECIMAL() {
    _init_properties_HexExtensions_kt__wu8rc3();
    return HEX_DIGITS_TO_DECIMAL;
  }
  var HEX_DIGITS_TO_DECIMAL;
  var HEX_DIGITS_TO_LONG_DECIMAL;
  function access$_get_HEX_DIGITS_TO_DECIMAL_$tHexExtensionsKt_n4nhcp() {
    return get_HEX_DIGITS_TO_DECIMAL();
  }
  var properties_initialized_HexExtensions_kt_h16sbl;
  function _init_properties_HexExtensions_kt__wu8rc3() {
    var state = properties_initialized_HexExtensions_kt_h16sbl;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_HexExtensions_kt_h16sbl = 0;
    try {
      var tmp = 0;
      var tmp_0 = new Int32Array(256);
      while (tmp < 256) {
        var tmp_1 = tmp;
        // Inline function 'kotlin.code' call
        var this_0 = charCodeAt('0123456789abcdef', tmp_1 >> 4);
        var tmp_2 = Char$toInt_impl_972ymf(this_0) << 8;
        // Inline function 'kotlin.code' call
        var this_1 = charCodeAt('0123456789abcdef', tmp_1 & 15);
        tmp_0[tmp_1] = tmp_2 | Char$toInt_impl_972ymf(this_1);
        tmp = tmp + 1 | 0;
      }
      BYTE_TO_LOWER_CASE_HEX_DIGITS = tmp_0;
      var tmp_3 = 0;
      var tmp_4 = new Int32Array(256);
      while (tmp_3 < 256) {
        var tmp_5 = tmp_3;
        // Inline function 'kotlin.code' call
        var this_2 = charCodeAt('0123456789ABCDEF', tmp_5 >> 4);
        var tmp_6 = Char$toInt_impl_972ymf(this_2) << 8;
        // Inline function 'kotlin.code' call
        var this_3 = charCodeAt('0123456789ABCDEF', tmp_5 & 15);
        tmp_4[tmp_5] = tmp_6 | Char$toInt_impl_972ymf(this_3);
        tmp_3 = tmp_3 + 1 | 0;
      }
      BYTE_TO_UPPER_CASE_HEX_DIGITS = tmp_4;
      var tmp_7 = 0;
      var tmp_8 = new Int32Array(256);
      while (tmp_7 < 256) {
        tmp_8[tmp_7] = -1;
        tmp_7 = tmp_7 + 1 | 0;
      }
      // Inline function 'kotlin.apply' call
      // Inline function 'kotlin.text.forEachIndexed' call
      var index = 0;
      var indexedObject = '0123456789abcdef';
      var inductionVariable = 0;
      while (inductionVariable < charSequenceLength(indexedObject)) {
        var item = charSequenceGet(indexedObject, inductionVariable);
        inductionVariable = inductionVariable + 1 | 0;
        var _unary__edvuaz = index;
        index = _unary__edvuaz + 1 | 0;
        // Inline function 'kotlin.code' call
        tmp_8[Char$toInt_impl_972ymf(item)] = _unary__edvuaz;
      }
      // Inline function 'kotlin.text.forEachIndexed' call
      var index_0 = 0;
      var indexedObject_0 = '0123456789ABCDEF';
      var inductionVariable_0 = 0;
      while (inductionVariable_0 < charSequenceLength(indexedObject_0)) {
        var item_0 = charSequenceGet(indexedObject_0, inductionVariable_0);
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        var _unary__edvuaz_0 = index_0;
        index_0 = _unary__edvuaz_0 + 1 | 0;
        // Inline function 'kotlin.code' call
        tmp_8[Char$toInt_impl_972ymf(item_0)] = _unary__edvuaz_0;
      }
      HEX_DIGITS_TO_DECIMAL = tmp_8;
      var tmp_9 = 0;
      var tmp_10 = longArray(256);
      while (tmp_9 < 256) {
        tmp_10[tmp_9] = new Long(-1, -1);
        tmp_9 = tmp_9 + 1 | 0;
      }
      // Inline function 'kotlin.apply' call
      // Inline function 'kotlin.text.forEachIndexed' call
      var index_1 = 0;
      var indexedObject_1 = '0123456789abcdef';
      var inductionVariable_1 = 0;
      while (inductionVariable_1 < charSequenceLength(indexedObject_1)) {
        var item_1 = charSequenceGet(indexedObject_1, inductionVariable_1);
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        var _unary__edvuaz_1 = index_1;
        index_1 = _unary__edvuaz_1 + 1 | 0;
        // Inline function 'kotlin.code' call
        tmp_10[Char$toInt_impl_972ymf(item_1)] = fromInt(_unary__edvuaz_1);
      }
      // Inline function 'kotlin.text.forEachIndexed' call
      var index_2 = 0;
      var indexedObject_2 = '0123456789ABCDEF';
      var inductionVariable_2 = 0;
      while (inductionVariable_2 < charSequenceLength(indexedObject_2)) {
        var item_2 = charSequenceGet(indexedObject_2, inductionVariable_2);
        inductionVariable_2 = inductionVariable_2 + 1 | 0;
        var _unary__edvuaz_2 = index_2;
        index_2 = _unary__edvuaz_2 + 1 | 0;
        // Inline function 'kotlin.code' call
        tmp_10[Char$toInt_impl_972ymf(item_2)] = fromInt(_unary__edvuaz_2);
      }
      HEX_DIGITS_TO_LONG_DECIMAL = tmp_10;
    } catch ($p) {
      var reason = $p;
      properties_initialized_HexExtensions_kt_h16sbl = 2;
      staticInitializationFailure(reason);
    }
  }
  function trimIndent(_this__u8e3s4) {
    return replaceIndent(_this__u8e3s4, '');
  }
  function replaceIndent(_this__u8e3s4, newIndent) {
    newIndent = newIndent === VOID ? '' : newIndent;
    var lines_0 = lines(_this__u8e3s4);
    // Inline function 'kotlin.collections.filter' call
    // Inline function 'kotlin.collections.filterTo' call
    var destination = ArrayList$ArrayList_init_$Create$();
    var _iterator__ex2g4s = lines_0.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      // Inline function 'kotlin.text.isNotBlank' call
      if (!isBlank(element)) {
        destination.y(element);
      }
    }
    // Inline function 'kotlin.collections.map' call
    // Inline function 'kotlin.collections.mapTo' call
    var destination_0 = ArrayList$ArrayList_init_$Create$_0(collectionSizeOrDefault(destination, 10));
    var _iterator__ex2g4s_0 = destination.t();
    while (_iterator__ex2g4s_0.u()) {
      var item = _iterator__ex2g4s_0.v();
      var tmp$ret$6 = indentWidth(item);
      destination_0.y(tmp$ret$6);
    }
    var tmp0_elvis_lhs = minOrNull(destination_0);
    var minCommonIndent = tmp0_elvis_lhs == null ? 0 : tmp0_elvis_lhs;
    var tmp2 = _this__u8e3s4.length + imul(newIndent.length, lines_0.z()) | 0;
    // Inline function 'kotlin.text.reindent' call
    var indentAddFunction = getIndentFunction(newIndent);
    var lastIndex = get_lastIndex_2(lines_0);
    // Inline function 'kotlin.collections.mapIndexedNotNull' call
    // Inline function 'kotlin.collections.mapIndexedNotNullTo' call
    var destination_1 = ArrayList$ArrayList_init_$Create$();
    // Inline function 'kotlin.collections.forEachIndexed' call
    var index = 0;
    var _iterator__ex2g4s_1 = lines_0.t();
    while (_iterator__ex2g4s_1.u()) {
      var item_0 = _iterator__ex2g4s_1.v();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      var index_0 = checkIndexOverflow(_unary__edvuaz);
      var tmp;
      if ((index_0 === 0 || index_0 === lastIndex) && isBlank(item_0)) {
        tmp = null;
      } else {
        var tmp0_safe_receiver = drop(item_0, minCommonIndent);
        var tmp_0;
        if (tmp0_safe_receiver == null) {
          tmp_0 = null;
        } else {
          // Inline function 'kotlin.let' call
          tmp_0 = indentAddFunction(tmp0_safe_receiver);
        }
        var tmp1_elvis_lhs = tmp_0;
        tmp = tmp1_elvis_lhs == null ? item_0 : tmp1_elvis_lhs;
      }
      var tmp0_safe_receiver_0 = tmp;
      if (tmp0_safe_receiver_0 == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        destination_1.y(tmp0_safe_receiver_0);
      }
    }
    return joinTo_0(destination_1, StringBuilder$StringBuilder_init_$Create$(tmp2), '\n').toString();
  }
  function indentWidth(_this__u8e3s4) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlin.text.indexOfFirst' call
      var inductionVariable = 0;
      var last = charSequenceLength(_this__u8e3s4) - 1 | 0;
      if (inductionVariable <= last)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          var it = charSequenceGet(_this__u8e3s4, index);
          if (!isWhitespace(it)) {
            tmp$ret$0 = index;
            break $l$block;
          }
        }
         while (inductionVariable <= last);
      tmp$ret$0 = -1;
    }
    // Inline function 'kotlin.let' call
    var it_0 = tmp$ret$0;
    return it_0 === -1 ? _this__u8e3s4.length : it_0;
  }
  function getIndentFunction(indent) {
    var tmp;
    // Inline function 'kotlin.text.isEmpty' call
    if (charSequenceLength(indent) === 0) {
      tmp = getIndentFunction$lambda;
    } else {
      tmp = getIndentFunction$lambda_0(indent);
    }
    return tmp;
  }
  function getIndentFunction$lambda(line) {
    return line;
  }
  function getIndentFunction$lambda_0($indent) {
    return function (line) {
      return $indent + line;
    };
  }
  function toIntOrNull(_this__u8e3s4) {
    return toIntOrNull_0(_this__u8e3s4, 10);
  }
  function toIntOrNull_0(_this__u8e3s4, radix) {
    checkRadix(radix);
    var length = _this__u8e3s4.length;
    if (length === 0)
      return null;
    var start;
    var isNegative;
    var limit;
    var firstChar = charCodeAt(_this__u8e3s4, 0);
    if (Char$compareTo_impl_dm7mnv(firstChar, Char$__init__impl__fq95zl(48)) < 0) {
      if (length === 1)
        return null;
      start = 1;
      if (firstChar === Char$__init__impl__fq95zl(45)) {
        isNegative = true;
        limit = -2147483648;
      } else if (firstChar === Char$__init__impl__fq95zl(43)) {
        isNegative = false;
        limit = -2147483647;
      } else
        return null;
    } else {
      start = 0;
      isNegative = false;
      limit = -2147483647;
    }
    var limitForMaxRadix = -59652323;
    var limitBeforeMul = limitForMaxRadix;
    var result = 0;
    var inductionVariable = start;
    if (inductionVariable < length)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var digit = digitOf(charCodeAt(_this__u8e3s4, i), radix);
        if (digit < 0)
          return null;
        if (result < limitBeforeMul) {
          if (limitBeforeMul === limitForMaxRadix) {
            limitBeforeMul = limit / radix | 0;
            if (result < limitBeforeMul) {
              return null;
            }
          } else {
            return null;
          }
        }
        result = imul(result, radix);
        if (result < (limit + digit | 0))
          return null;
        result = result - digit | 0;
      }
       while (inductionVariable < length);
    return isNegative ? result : -result | 0;
  }
  function numberFormatError(input) {
    throw NumberFormatException$NumberFormatException_init_$Create$_0("Invalid number format: '" + input + "'");
  }
  function toLongOrNull(_this__u8e3s4) {
    return toLongOrNull_0(_this__u8e3s4, 10);
  }
  function toLongOrNull_0(_this__u8e3s4, radix) {
    checkRadix(radix);
    var length = _this__u8e3s4.length;
    if (length === 0)
      return null;
    var start;
    var isNegative;
    var limit;
    var firstChar = charCodeAt(_this__u8e3s4, 0);
    if (Char$compareTo_impl_dm7mnv(firstChar, Char$__init__impl__fq95zl(48)) < 0) {
      if (length === 1)
        return null;
      start = 1;
      if (firstChar === Char$__init__impl__fq95zl(45)) {
        isNegative = true;
        limit = new Long(0, -2147483648);
      } else if (firstChar === Char$__init__impl__fq95zl(43)) {
        isNegative = false;
        limit = new Long(1, -2147483648);
      } else
        return null;
    } else {
      start = 0;
      isNegative = false;
      limit = new Long(1, -2147483648);
    }
    // Inline function 'kotlin.Long.div' call
    var this_0 = new Long(1, -2147483648);
    var limitForMaxRadix = divide(this_0, fromInt(36));
    var limitBeforeMul = limitForMaxRadix;
    var result = new Long(0, 0);
    var inductionVariable = start;
    if (inductionVariable < length)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var digit = digitOf(charCodeAt(_this__u8e3s4, i), radix);
        if (digit < 0)
          return null;
        if (compare(result, limitBeforeMul) < 0) {
          if (equalsLong(limitBeforeMul, limitForMaxRadix)) {
            // Inline function 'kotlin.Long.div' call
            var this_1 = limit;
            limitBeforeMul = divide(this_1, fromInt(radix));
            if (compare(result, limitBeforeMul) < 0) {
              return null;
            }
          } else {
            return null;
          }
        }
        // Inline function 'kotlin.Long.times' call
        var this_2 = result;
        result = multiply(this_2, fromInt(radix));
        var tmp = result;
        // Inline function 'kotlin.Long.plus' call
        var this_3 = limit;
        var tmp$ret$3 = add(this_3, fromInt(digit));
        if (compare(tmp, tmp$ret$3) < 0)
          return null;
        // Inline function 'kotlin.Long.minus' call
        var this_4 = result;
        result = subtract(this_4, fromInt(digit));
      }
       while (inductionVariable < length);
    return isNegative ? result : negate(result);
  }
  function isBlank(_this__u8e3s4) {
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlin.text.all' call
      var inductionVariable = 0;
      while (inductionVariable < charSequenceLength(_this__u8e3s4)) {
        var element = charSequenceGet(_this__u8e3s4, inductionVariable);
        inductionVariable = inductionVariable + 1 | 0;
        if (!isWhitespace(element)) {
          tmp$ret$0 = false;
          break $l$block;
        }
      }
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  }
  function padStart(_this__u8e3s4, length, padChar) {
    padChar = padChar === VOID ? Char$__init__impl__fq95zl(32) : padChar;
    return toString_1(padStart_0(isCharSequence(_this__u8e3s4) ? _this__u8e3s4 : THROW_CCE(), length, padChar));
  }
  function get_lastIndex_3(_this__u8e3s4) {
    return charSequenceLength(_this__u8e3s4) - 1 | 0;
  }
  function padStart_0(_this__u8e3s4, length, padChar) {
    padChar = padChar === VOID ? Char$__init__impl__fq95zl(32) : padChar;
    if (length < 0)
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Desired length ' + length + ' is less than zero.');
    if (length <= charSequenceLength(_this__u8e3s4))
      return charSequenceSubSequence(_this__u8e3s4, 0, charSequenceLength(_this__u8e3s4));
    var sb = StringBuilder$StringBuilder_init_$Create$(length);
    var inductionVariable = 1;
    var last = length - charSequenceLength(_this__u8e3s4) | 0;
    if (inductionVariable <= last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        sb.s(padChar);
      }
       while (!(i === last));
    sb.x(_this__u8e3s4);
    return sb;
  }
  function regionMatchesImpl(_this__u8e3s4, thisOffset, other, otherOffset, length, ignoreCase) {
    if (otherOffset < 0 || thisOffset < 0 || thisOffset > (charSequenceLength(_this__u8e3s4) - length | 0) || otherOffset > (charSequenceLength(other) - length | 0)) {
      return false;
    }
    var inductionVariable = 0;
    if (inductionVariable < length)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (!equals_1(charSequenceGet(_this__u8e3s4, thisOffset + index | 0), charSequenceGet(other, otherOffset + index | 0), ignoreCase))
          return false;
      }
       while (inductionVariable < length);
    return true;
  }
  function indexOf_0(_this__u8e3s4, char, startIndex, ignoreCase) {
    startIndex = startIndex === VOID ? 0 : startIndex;
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    var tmp;
    var tmp_0;
    if (ignoreCase) {
      tmp_0 = true;
    } else {
      tmp_0 = !(typeof _this__u8e3s4 === 'string');
    }
    if (tmp_0) {
      // Inline function 'kotlin.charArrayOf' call
      var tmp$ret$0 = charArrayOf([char]);
      tmp = indexOfAny(_this__u8e3s4, tmp$ret$0, startIndex, ignoreCase);
    } else {
      // Inline function 'kotlin.text.nativeIndexOf' call
      // Inline function 'kotlin.text.nativeIndexOf' call
      var str = toString(char);
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.indexOf(str, startIndex);
    }
    return tmp;
  }
  function removeSuffix(_this__u8e3s4, suffix) {
    if (endsWith_0(_this__u8e3s4, suffix)) {
      return substring_0(_this__u8e3s4, 0, _this__u8e3s4.length - charSequenceLength(suffix) | 0);
    }
    return _this__u8e3s4;
  }
  function substringBefore(_this__u8e3s4, delimiter, missingDelimiterValue) {
    missingDelimiterValue = missingDelimiterValue === VOID ? _this__u8e3s4 : missingDelimiterValue;
    var index = indexOf_0(_this__u8e3s4, delimiter);
    return index === -1 ? missingDelimiterValue : substring_0(_this__u8e3s4, 0, index);
  }
  function substringAfter(_this__u8e3s4, delimiter, missingDelimiterValue) {
    missingDelimiterValue = missingDelimiterValue === VOID ? _this__u8e3s4 : missingDelimiterValue;
    var index = indexOf_0(_this__u8e3s4, delimiter);
    return index === -1 ? missingDelimiterValue : substring_0(_this__u8e3s4, index + 1 | 0, _this__u8e3s4.length);
  }
  function contains_1(_this__u8e3s4, other, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    var tmp;
    if (typeof other === 'string') {
      tmp = indexOf_1(_this__u8e3s4, other, VOID, ignoreCase) >= 0;
    } else {
      tmp = indexOf_2(_this__u8e3s4, other, 0, charSequenceLength(_this__u8e3s4), ignoreCase) >= 0;
    }
    return tmp;
  }
  function toBooleanStrictOrNull(_this__u8e3s4) {
    switch (_this__u8e3s4) {
      case 'true':
        return true;
      case 'false':
        return false;
      default:
        return null;
    }
  }
  function lastIndexOf(_this__u8e3s4, string, startIndex, ignoreCase) {
    startIndex = startIndex === VOID ? get_lastIndex_3(_this__u8e3s4) : startIndex;
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    var tmp;
    var tmp_0;
    if (ignoreCase) {
      tmp_0 = true;
    } else {
      tmp_0 = !(typeof _this__u8e3s4 === 'string');
    }
    if (tmp_0) {
      tmp = indexOf_2(_this__u8e3s4, string, startIndex, 0, ignoreCase, true);
    } else {
      // Inline function 'kotlin.text.nativeLastIndexOf' call
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.lastIndexOf(string, startIndex);
    }
    return tmp;
  }
  function indexOf_1(_this__u8e3s4, string, startIndex, ignoreCase) {
    startIndex = startIndex === VOID ? 0 : startIndex;
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    var tmp;
    var tmp_0;
    if (ignoreCase) {
      tmp_0 = true;
    } else {
      tmp_0 = !(typeof _this__u8e3s4 === 'string');
    }
    if (tmp_0) {
      tmp = indexOf_2(_this__u8e3s4, string, startIndex, charSequenceLength(_this__u8e3s4), ignoreCase);
    } else {
      // Inline function 'kotlin.text.nativeIndexOf' call
      // Inline function 'kotlin.js.asDynamic' call
      tmp = _this__u8e3s4.indexOf(string, startIndex);
    }
    return tmp;
  }
  function indexOfAny(_this__u8e3s4, chars, startIndex, ignoreCase) {
    startIndex = startIndex === VOID ? 0 : startIndex;
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    var tmp;
    if (!ignoreCase && chars.length === 1) {
      tmp = typeof _this__u8e3s4 === 'string';
    } else {
      tmp = false;
    }
    if (tmp) {
      var char = single(chars);
      // Inline function 'kotlin.text.nativeIndexOf' call
      // Inline function 'kotlin.text.nativeIndexOf' call
      var str = toString(char);
      // Inline function 'kotlin.js.asDynamic' call
      return _this__u8e3s4.indexOf(str, startIndex);
    }
    var inductionVariable = coerceAtLeast(startIndex, 0);
    var last = get_lastIndex_3(_this__u8e3s4);
    if (inductionVariable <= last)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var charAtIndex = charSequenceGet(_this__u8e3s4, index);
        var tmp$ret$3;
        $l$block: {
          // Inline function 'kotlin.collections.any' call
          var inductionVariable_0 = 0;
          var last_0 = chars.length;
          while (inductionVariable_0 < last_0) {
            var element = chars[inductionVariable_0];
            inductionVariable_0 = inductionVariable_0 + 1 | 0;
            if (equals_1(element, charAtIndex, ignoreCase)) {
              tmp$ret$3 = true;
              break $l$block;
            }
          }
          tmp$ret$3 = false;
        }
        if (tmp$ret$3)
          return index;
      }
       while (!(index === last));
    return -1;
  }
  function endsWith_0(_this__u8e3s4, suffix, ignoreCase) {
    ignoreCase = ignoreCase === VOID ? false : ignoreCase;
    var tmp;
    var tmp_0;
    if (!ignoreCase) {
      tmp_0 = typeof _this__u8e3s4 === 'string';
    } else {
      tmp_0 = false;
    }
    if (tmp_0) {
      tmp = typeof suffix === 'string';
    } else {
      tmp = false;
    }
    if (tmp)
      return endsWith(_this__u8e3s4, suffix);
    else {
      return regionMatchesImpl(_this__u8e3s4, charSequenceLength(_this__u8e3s4) - charSequenceLength(suffix) | 0, suffix, 0, charSequenceLength(suffix), ignoreCase);
    }
  }
  function indexOf_2(_this__u8e3s4, other, startIndex, endIndex, ignoreCase, last) {
    last = last === VOID ? false : last;
    var indices = !last ? numberRangeToNumber(coerceAtLeast(startIndex, 0), coerceAtMost(endIndex, charSequenceLength(_this__u8e3s4))) : downTo(coerceAtMost(startIndex, get_lastIndex_3(_this__u8e3s4)), coerceAtLeast(endIndex, 0));
    var tmp;
    if (typeof _this__u8e3s4 === 'string') {
      tmp = typeof other === 'string';
    } else {
      tmp = false;
    }
    if (tmp) {
      var inductionVariable = indices.h1_1;
      var last_0 = indices.i1_1;
      var step = indices.j1_1;
      if (step > 0 && inductionVariable <= last_0 || (step < 0 && last_0 <= inductionVariable))
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + step | 0;
          if (regionMatches(other, 0, _this__u8e3s4, index, other.length, ignoreCase))
            return index;
        }
         while (!(index === last_0));
    } else {
      var inductionVariable_0 = indices.h1_1;
      var last_1 = indices.i1_1;
      var step_0 = indices.j1_1;
      if (step_0 > 0 && inductionVariable_0 <= last_1 || (step_0 < 0 && last_1 <= inductionVariable_0))
        do {
          var index_0 = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + step_0 | 0;
          if (regionMatchesImpl(other, 0, _this__u8e3s4, index_0, charSequenceLength(other), ignoreCase))
            return index_0;
        }
         while (!(index_0 === last_1));
    }
    return -1;
  }
  function lines(_this__u8e3s4) {
    return toList_1(lineSequence(_this__u8e3s4));
  }
  function lineSequence(_this__u8e3s4) {
    // Inline function 'kotlin.sequences.Sequence' call
    return new lineSequence$$inlined$Sequence$1(_this__u8e3s4);
  }
  var LinesIterator$State$instance;
  function LinesIterator$State() {
    this.qb_1 = 0;
    this.rb_1 = 1;
    this.sb_1 = 2;
  }
  function LinesIterator(string) {
    this.tb_1 = string;
    this.ub_1 = 0;
    this.vb_1 = 0;
    this.wb_1 = 0;
    this.xb_1 = 0;
  }
  protoOf(LinesIterator).u = function () {
    if (!(this.ub_1 === 0)) {
      return this.ub_1 === 1;
    }
    if (this.xb_1 < 0) {
      this.ub_1 = 2;
      return false;
    }
    var _delimiterLength = -1;
    var _delimiterStartIndex = charSequenceLength(this.tb_1);
    var inductionVariable = this.vb_1;
    var last = charSequenceLength(this.tb_1);
    if (inductionVariable < last)
      $l$loop: do {
        var idx = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var c = charSequenceGet(this.tb_1, idx);
        if (c === Char$__init__impl__fq95zl(10) || c === Char$__init__impl__fq95zl(13)) {
          _delimiterLength = c === Char$__init__impl__fq95zl(13) && (idx + 1 | 0) < charSequenceLength(this.tb_1) && charSequenceGet(this.tb_1, idx + 1 | 0) === Char$__init__impl__fq95zl(10) ? 2 : 1;
          _delimiterStartIndex = idx;
          break $l$loop;
        }
      }
       while (inductionVariable < last);
    this.ub_1 = 1;
    this.xb_1 = _delimiterLength;
    this.wb_1 = _delimiterStartIndex;
    return true;
  };
  protoOf(LinesIterator).v = function () {
    if (!this.u()) {
      throw NoSuchElementException$NoSuchElementException_init_$Create$();
    }
    this.ub_1 = 0;
    var lastIndex = this.wb_1;
    var firstIndex = this.vb_1;
    this.vb_1 = this.wb_1 + this.xb_1 | 0;
    // Inline function 'kotlin.text.substring' call
    var this_0 = this.tb_1;
    return toString_1(charSequenceSubSequence(this_0, firstIndex, lastIndex));
  };
  function lineSequence$$inlined$Sequence$1($this_lineSequence) {
    this.yb_1 = $this_lineSequence;
  }
  protoOf(lineSequence$$inlined$Sequence$1).t = function () {
    return new LinesIterator(this.yb_1);
  };
  var Duration$Companion$instance;
  function Duration$Companion$getInstance() {
    Duration$static_init();
    return Duration$Companion$instance;
  }
  var Duration$static_init_state;
  function Duration$static_init() {
    var state = Duration$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Duration);
    }
    Duration$static_init_state = 0;
    try {
      if (Duration$Companion$instance == null)
        new Duration$Companion();
    } catch ($p) {
      var reason = $p;
      Duration$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function Duration$__init__impl__o67ohd(rawValue) {
    Duration$static_init();
    return rawValue;
  }
  function Duration$_get_rawValue__btnzgu($this) {
    return $this;
  }
  function Duration$_get_value__3ekvbk($this) {
    return shiftRight(Duration$_get_rawValue__btnzgu($this), 1);
  }
  function Duration$isInNanos($this) {
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    return (convertToInt(Duration$_get_rawValue__btnzgu($this)) & 1) === 0;
  }
  function Duration$isInMillis($this) {
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    return (convertToInt(Duration$_get_rawValue__btnzgu($this)) & 1) === 1;
  }
  function Duration$_get_storageUnit__slb9wi($this) {
    return Duration$isInNanos($this) ? DurationUnit$NANOSECONDS$getInstance() : DurationUnit$MILLISECONDS$getInstance();
  }
  function Duration$Companion() {
    Duration$Companion$instance = this;
    this.zb_1 = Duration$__init__impl__o67ohd(new Long(0, 0));
    this.ac_1 = durationOfMillis(new Long(-1, 1073741823));
    this.bc_1 = durationOfMillis(new Long(1, -1073741824));
    this.cc_1 = new Long(-16162, 2147483647);
    this.dc_1 = Duration$__init__impl__o67ohd(new Long(-16162, 2147483647));
  }
  protoOf(Duration$Companion).ec = function (rawValue) {
    // Inline function 'kotlin.apply' call
    var this_0 = new Duration(Duration$__init__impl__o67ohd(rawValue));
    var $this$apply = this_0.fc_1;
    // Inline function 'kotlin.time.durationAssertionsEnabled' call
    if (true) {
      if (Duration$isInNanos($this$apply)) {
        var containsArg = Duration$_get_value__3ekvbk($this$apply);
        if (!(compare(new Long(387905, -1073741824), containsArg) <= 0 ? compare(containsArg, new Long(-387905, 1073741823)) <= 0 : false))
          throw AssertionError$AssertionError_init_$Create$_0(Duration$_get_value__3ekvbk($this$apply).toString() + ' ns is out of nanoseconds range');
      } else {
        var tmp;
        // Inline function 'kotlin.time.isFiniteMillis' call
        var this_1 = Duration$_get_value__3ekvbk($this$apply);
        if (!(compare(new Long(1, -1073741824), this_1) < 0 && compare(this_1, new Long(-1, 1073741823)) < 0)) {
          // Inline function 'kotlin.time.isInfiniteMillis' call
          var this_2 = Duration$_get_value__3ekvbk($this$apply);
          tmp = !(equalsLong(this_2, new Long(-1, 1073741823)) || equalsLong(this_2, new Long(1, -1073741824)));
        } else {
          tmp = false;
        }
        if (tmp)
          throw AssertionError$AssertionError_init_$Create$_0(Duration$_get_value__3ekvbk($this$apply).toString() + ' ms is out of milliseconds range');
        var containsArg_0 = Duration$_get_value__3ekvbk($this$apply);
        if (compare(new Long(1108857478, -1074), containsArg_0) <= 0 ? compare(containsArg_0, new Long(-1108857478, 1073)) <= 0 : false)
          throw AssertionError$AssertionError_init_$Create$_0(Duration$_get_value__3ekvbk($this$apply).toString() + ' ms is denormalized');
      }
    }
    return this_0.fc_1;
  };
  protoOf(Duration$Companion).gc = function (value) {
    var tmp;
    try {
      // Inline function 'kotlin.apply' call
      var this_0 = new Duration(parseDuration(value, true));
      var $this$apply = this_0.fc_1;
      // Inline function 'kotlin.check' call
      if (!!equals($this$apply, Duration$Companion$getInstance().dc_1)) {
        var message = 'invariant failed';
        throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
      }
      tmp = this_0.fc_1;
    } catch ($p) {
      if ($p instanceof IllegalArgumentException) {
        var e = $p;
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_1("Invalid ISO duration string format: '" + value + "'.", e);
      } else {
        throw $p;
      }
    }
    return tmp;
  };
  function Duration$unaryMinus_impl_qmjnd0($this) {
    var tmp = negate(Duration$_get_value__3ekvbk($this));
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    var tmp$ret$0 = convertToInt(Duration$_get_rawValue__btnzgu($this)) & 1;
    return durationOf(tmp, tmp$ret$0);
  }
  function Duration$plus_impl_49wltv($this, other) {
    var tmp;
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    if ((convertToInt(Duration$_get_rawValue__btnzgu($this)) & 1) === (convertToInt(Duration$_get_rawValue__btnzgu(other)) & 1)) {
      var tmp_0;
      if (Duration$isInNanos($this)) {
        tmp_0 = durationOfNanosNormalized(add(Duration$_get_value__3ekvbk($this), Duration$_get_value__3ekvbk(other)));
      } else {
        // Inline function 'kotlin.let' call
        var it = addMillisWithoutOverflow(Duration$_get_value__3ekvbk($this), Duration$_get_value__3ekvbk(other));
        var tmp_1;
        if (equalsLong(it, new Long(-16162, 2147483647))) {
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Summing infinite durations of different signs yields an undefined result.');
        } else {
          // Inline function 'kotlin.time.isInfiniteMillis' call
          if (equalsLong(it, new Long(-1, 1073741823)) || equalsLong(it, new Long(1, -1073741824))) {
            tmp_1 = durationOfMillis(it);
          } else {
            tmp_1 = durationOfMillisNormalized(it);
          }
        }
        tmp_0 = tmp_1;
      }
      tmp = tmp_0;
    } else {
      if (Duration$isInMillis($this)) {
        tmp = Duration$addValuesMixedRanges($this, Duration$_get_value__3ekvbk($this), Duration$_get_value__3ekvbk(other));
      } else {
        tmp = Duration$addValuesMixedRanges($this, Duration$_get_value__3ekvbk(other), Duration$_get_value__3ekvbk($this));
      }
    }
    return tmp;
  }
  function Duration$addValuesMixedRanges($this, thisMillis, otherNanos) {
    var otherMillis = nanosToMillis(otherNanos);
    var resultMillis = addMillisWithoutOverflow(thisMillis, otherMillis);
    var tmp;
    if (compare(new Long(1108857478, -1074), resultMillis) <= 0 ? compare(resultMillis, new Long(-1108857478, 1073)) <= 0 : false) {
      var otherNanoRemainder = subtract(otherNanos, millisToNanos(otherMillis));
      tmp = durationOfNanos(add(millisToNanos(resultMillis), otherNanoRemainder));
    } else {
      tmp = durationOfMillis(resultMillis);
    }
    return tmp;
  }
  function Duration$isNegative_impl_dzyfr6($this) {
    return compare(Duration$_get_rawValue__btnzgu($this), new Long(0, 0)) < 0;
  }
  function Duration$isInfinite_impl_twgfcx($this) {
    return equalsLong(Duration$_get_rawValue__btnzgu($this), Duration$_get_rawValue__btnzgu(Duration$Companion$getInstance().ac_1)) || equalsLong(Duration$_get_rawValue__btnzgu($this), Duration$_get_rawValue__btnzgu(Duration$Companion$getInstance().bc_1));
  }
  function Duration$__get_absoluteValue__impl__iivgv8($this) {
    return Duration$isNegative_impl_dzyfr6($this) ? Duration$unaryMinus_impl_qmjnd0($this) : $this;
  }
  function Duration$compareTo_impl_ftdocj($this, other) {
    var compareBits = bitwiseXor(Duration$_get_rawValue__btnzgu($this), Duration$_get_rawValue__btnzgu(other));
    if (compare(compareBits, new Long(0, 0)) < 0 || (convertToInt(compareBits) & 1) === 0)
      return Duration$_get_rawValue__btnzgu($this).u2(Duration$_get_rawValue__btnzgu(other));
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    // Inline function 'kotlin.time.Duration.unitDiscriminator' call
    var r = (convertToInt(Duration$_get_rawValue__btnzgu($this)) & 1) - (convertToInt(Duration$_get_rawValue__btnzgu(other)) & 1) | 0;
    return Duration$isNegative_impl_dzyfr6($this) ? -r | 0 : r;
  }
  function Duration$compareTo_impl_ftdocj_0($this, other) {
    var tmp = ensureNotNull(other);
    return Duration$compareTo_impl_ftdocj($this.fc_1, tmp instanceof Duration ? tmp.fc_1 : THROW_CCE());
  }
  function Duration$__get_hoursComponent__impl__bhimka($this) {
    var tmp;
    if (Duration$isInfinite_impl_twgfcx($this)) {
      tmp = 0;
    } else {
      // Inline function 'kotlin.Long.rem' call
      var this_0 = Duration$__get_inWholeHours__impl__mjwij9($this);
      var tmp$ret$0 = modulo(this_0, fromInt(24));
      tmp = convertToInt(tmp$ret$0);
    }
    return tmp;
  }
  function Duration$__get_minutesComponent__impl__iy6gju($this) {
    var tmp;
    if (Duration$isInfinite_impl_twgfcx($this)) {
      tmp = 0;
    } else {
      // Inline function 'kotlin.Long.rem' call
      var this_0 = Duration$__get_inWholeMinutes__impl__9ojn1h($this);
      var tmp$ret$0 = modulo(this_0, fromInt(60));
      tmp = convertToInt(tmp$ret$0);
    }
    return tmp;
  }
  function Duration$__get_secondsComponent__impl__oje7l6($this) {
    var tmp;
    if (Duration$isInfinite_impl_twgfcx($this)) {
      tmp = 0;
    } else {
      // Inline function 'kotlin.Long.rem' call
      var this_0 = Duration$__get_inWholeSeconds__impl__lpv7y3($this);
      var tmp$ret$0 = modulo(this_0, fromInt(60));
      tmp = convertToInt(tmp$ret$0);
    }
    return tmp;
  }
  function Duration$__get_nanosecondsComponent__impl__lrl452($this) {
    var tmp;
    if (Duration$isInfinite_impl_twgfcx($this)) {
      tmp = 0;
    } else if (Duration$isInMillis($this)) {
      // Inline function 'kotlin.Long.rem' call
      var this_0 = Duration$_get_value__3ekvbk($this);
      var tmp$ret$0 = modulo(this_0, fromInt(1000));
      tmp = convertToInt(millisToNanos(tmp$ret$0));
    } else {
      var tmp0 = Duration$_get_value__3ekvbk($this);
      // Inline function 'kotlin.Long.rem' call
      var other = 1000000000;
      var tmp$ret$1 = modulo(tmp0, fromInt(other));
      tmp = convertToInt(tmp$ret$1);
    }
    return tmp;
  }
  function Duration$toLong_impl_4kvk4m($this, unit) {
    var tmp0_subject = Duration$_get_rawValue__btnzgu($this);
    return equalsLong(tmp0_subject, Duration$_get_rawValue__btnzgu(Duration$Companion$getInstance().ac_1)) ? new Long(-1, 2147483647) : equalsLong(tmp0_subject, Duration$_get_rawValue__btnzgu(Duration$Companion$getInstance().bc_1)) ? new Long(0, -2147483648) : convertDurationUnit(Duration$_get_value__3ekvbk($this), Duration$_get_storageUnit__slb9wi($this), unit);
  }
  function Duration$__get_inWholeDays__impl__or2mtv($this) {
    return Duration$toLong_impl_4kvk4m($this, DurationUnit$DAYS$getInstance());
  }
  function Duration$__get_inWholeHours__impl__mjwij9($this) {
    return Duration$toLong_impl_4kvk4m($this, DurationUnit$HOURS$getInstance());
  }
  function Duration$__get_inWholeMinutes__impl__9ojn1h($this) {
    return Duration$toLong_impl_4kvk4m($this, DurationUnit$MINUTES$getInstance());
  }
  function Duration$__get_inWholeSeconds__impl__lpv7y3($this) {
    return Duration$toLong_impl_4kvk4m($this, DurationUnit$SECONDS$getInstance());
  }
  function Duration$toString_impl_o0n4dt($this) {
    var tmp0_subject = Duration$_get_rawValue__btnzgu($this);
    var tmp;
    if (equalsLong(tmp0_subject, new Long(0, 0))) {
      tmp = '0s';
    } else if (equalsLong(tmp0_subject, Duration$_get_rawValue__btnzgu(Duration$Companion$getInstance().ac_1))) {
      tmp = 'Infinity';
    } else if (equalsLong(tmp0_subject, Duration$_get_rawValue__btnzgu(Duration$Companion$getInstance().bc_1))) {
      tmp = '-Infinity';
    } else {
      var isNegative = Duration$isNegative_impl_dzyfr6($this);
      // Inline function 'kotlin.text.buildString' call
      // Inline function 'kotlin.apply' call
      var this_0 = StringBuilder$StringBuilder_init_$Create$_0();
      if (isNegative) {
        this_0.s(Char$__init__impl__fq95zl(45));
      }
      // Inline function 'kotlin.time.Duration.toComponents' call
      var this_1 = Duration$__get_absoluteValue__impl__iivgv8($this);
      var tmp0 = Duration$__get_inWholeDays__impl__or2mtv(this_1);
      var tmp2 = Duration$__get_hoursComponent__impl__bhimka(this_1);
      var tmp4 = Duration$__get_minutesComponent__impl__iy6gju(this_1);
      var tmp6 = Duration$__get_secondsComponent__impl__oje7l6(this_1);
      var nanoseconds = Duration$__get_nanosecondsComponent__impl__lrl452(this_1);
      var hasDays = !equalsLong(tmp0, new Long(0, 0));
      var hasHours = !(tmp2 === 0);
      var hasMinutes = !(tmp4 === 0);
      var hasSeconds = !(tmp6 === 0) || !(nanoseconds === 0);
      var components = 0;
      if (hasDays) {
        this_0.q9(tmp0).s(Char$__init__impl__fq95zl(100));
        components = components + 1 | 0;
      }
      if (hasHours || (hasDays && (hasMinutes || hasSeconds))) {
        var _unary__edvuaz = components;
        components = _unary__edvuaz + 1 | 0;
        if (_unary__edvuaz > 0) {
          this_0.s(Char$__init__impl__fq95zl(32));
        }
        this_0.p9(tmp2).s(Char$__init__impl__fq95zl(104));
      }
      if (hasMinutes || (hasSeconds && (hasHours || hasDays))) {
        var _unary__edvuaz_0 = components;
        components = _unary__edvuaz_0 + 1 | 0;
        if (_unary__edvuaz_0 > 0) {
          this_0.s(Char$__init__impl__fq95zl(32));
        }
        this_0.p9(tmp4).s(Char$__init__impl__fq95zl(109));
      }
      if (hasSeconds) {
        var _unary__edvuaz_1 = components;
        components = _unary__edvuaz_1 + 1 | 0;
        if (_unary__edvuaz_1 > 0) {
          this_0.s(Char$__init__impl__fq95zl(32));
        }
        if (!(tmp6 === 0) || hasDays || hasHours || hasMinutes) {
          Duration$appendFractional($this, this_0, tmp6, nanoseconds, 9, 's', false);
        } else if (nanoseconds >= 1000000) {
          Duration$appendFractional($this, this_0, nanoseconds / 1000000 | 0, nanoseconds % 1000000 | 0, 6, 'ms', false);
        } else if (nanoseconds >= 1000) {
          Duration$appendFractional($this, this_0, nanoseconds / 1000 | 0, nanoseconds % 1000 | 0, 3, 'us', false);
        } else
          this_0.p9(nanoseconds).q('ns');
      }
      if (isNegative && components > 1) {
        this_0.r9(1, Char$__init__impl__fq95zl(40)).s(Char$__init__impl__fq95zl(41));
      }
      tmp = this_0.toString();
    }
    return tmp;
  }
  function Duration$appendFractional($this, $receiver, whole, fractional, fractionalSize, unit, isoZeroes) {
    $receiver.p9(whole);
    if (!(fractional === 0)) {
      $receiver.s(Char$__init__impl__fq95zl(46));
      var fracString = padStart(fractional.toString(), fractionalSize, Char$__init__impl__fq95zl(48));
      var tmp$ret$0;
      $l$block: {
        // Inline function 'kotlin.text.indexOfLast' call
        var inductionVariable = charSequenceLength(fracString) - 1 | 0;
        if (0 <= inductionVariable)
          do {
            var index = inductionVariable;
            inductionVariable = inductionVariable + -1 | 0;
            if (!(charSequenceGet(fracString, index) === Char$__init__impl__fq95zl(48))) {
              tmp$ret$0 = index;
              break $l$block;
            }
          }
           while (0 <= inductionVariable);
        tmp$ret$0 = -1;
      }
      var nonZeroDigits = tmp$ret$0 + 1 | 0;
      if (!isoZeroes && nonZeroDigits < 3) {
        // Inline function 'kotlin.text.appendRange' call
        $receiver.o9(fracString, 0, nonZeroDigits);
      } else {
        // Inline function 'kotlin.text.appendRange' call
        var endIndex = imul((nonZeroDigits + 2 | 0) / 3 | 0, 3);
        $receiver.o9(fracString, 0, endIndex);
      }
    }
    $receiver.q(unit);
  }
  function Duration$toIsoString_impl_5nxjoi($this) {
    // Inline function 'kotlin.text.buildString' call
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$_0();
    if (Duration$isNegative_impl_dzyfr6($this)) {
      this_0.s(Char$__init__impl__fq95zl(45));
    }
    this_0.q('PT');
    // Inline function 'kotlin.time.Duration.toComponents' call
    var this_1 = Duration$__get_absoluteValue__impl__iivgv8($this);
    var tmp0 = Duration$__get_inWholeHours__impl__mjwij9(this_1);
    var tmp2 = Duration$__get_minutesComponent__impl__iy6gju(this_1);
    var tmp4 = Duration$__get_secondsComponent__impl__oje7l6(this_1);
    var nanoseconds = Duration$__get_nanosecondsComponent__impl__lrl452(this_1);
    var hours = tmp0;
    if (Duration$isInfinite_impl_twgfcx($this)) {
      hours = new Long(1316134911, 2328);
    }
    var hasHours = !equalsLong(hours, new Long(0, 0));
    var hasSeconds = !(tmp4 === 0) || !(nanoseconds === 0);
    var hasMinutes = !(tmp2 === 0) || (hasSeconds && hasHours);
    if (hasHours) {
      this_0.q9(hours).s(Char$__init__impl__fq95zl(72));
    }
    if (hasMinutes) {
      this_0.p9(tmp2).s(Char$__init__impl__fq95zl(77));
    }
    if (hasSeconds || (!hasHours && !hasMinutes)) {
      Duration$appendFractional($this, this_0, tmp4, nanoseconds, 9, 'S', true);
    }
    return this_0.toString();
  }
  function Duration$hashCode_impl_29h7ky($this) {
    return $this.hashCode();
  }
  function Duration$equals_impl_1dwio2($this, other) {
    if (!(other instanceof Duration))
      return false;
    var tmp0_other_with_cast = other.fc_1;
    if (!equalsLong($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function Duration(rawValue) {
    Duration$Companion$getInstance();
    this.fc_1 = rawValue;
  }
  protoOf(Duration).hc = function (other) {
    return Duration$compareTo_impl_ftdocj(this.fc_1, other);
  };
  protoOf(Duration).d = function (other) {
    return Duration$compareTo_impl_ftdocj_0(this, other);
  };
  protoOf(Duration).toString = function () {
    return Duration$toString_impl_o0n4dt(this.fc_1);
  };
  protoOf(Duration).hashCode = function () {
    return Duration$hashCode_impl_29h7ky(this.fc_1);
  };
  protoOf(Duration).equals = function (other) {
    return Duration$equals_impl_1dwio2(this.fc_1, other);
  };
  function durationOfMillis(normalMillis) {
    var tmp = Duration$Companion$getInstance();
    // Inline function 'kotlin.Long.plus' call
    var this_0 = shiftLeft(normalMillis, 1);
    var tmp$ret$0 = add(this_0, fromInt(1));
    return tmp.ec(tmp$ret$0);
  }
  function toDuration(_this__u8e3s4, unit) {
    var maxNsInUnit = convertDurationUnitOverflow(new Long(-387905, 1073741823), DurationUnit$NANOSECONDS$getInstance(), unit);
    var tmp;
    if (compare(negate(maxNsInUnit), _this__u8e3s4) <= 0 ? compare(_this__u8e3s4, maxNsInUnit) <= 0 : false) {
      tmp = durationOfNanos(convertDurationUnitOverflow(_this__u8e3s4, unit, DurationUnit$NANOSECONDS$getInstance()));
    } else if (unit.n2(DurationUnit$MILLISECONDS$getInstance()) >= 0) {
      var tmp_0 = get_sign(_this__u8e3s4);
      // Inline function 'kotlin.Long.plus' call
      var this_0 = new Long(0, -2147483648);
      var tmp$ret$0 = add(this_0, fromInt(1));
      tmp = durationOfMillis(multiply(numberToLong(tmp_0), convertDurationUnitToMilliseconds(abs(coerceAtLeast_0(_this__u8e3s4, tmp$ret$0)), unit)));
    } else {
      tmp = durationOfMillis(coerceIn(convertDurationUnit(_this__u8e3s4, unit, DurationUnit$MILLISECONDS$getInstance()), new Long(1, -1073741824), new Long(-1, 1073741823)));
    }
    return tmp;
  }
  function parseDuration(value, strictIso, throwException) {
    throwException = throwException === VOID ? true : throwException;
    // Inline function 'kotlin.text.isEmpty' call
    if (charSequenceLength(value) === 0) {
      // Inline function 'kotlin.time.handleError' call
      var message = 'The string is empty';
      if (throwException)
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message);
      return Duration$Companion$getInstance().dc_1;
    }
    var index = 0;
    var firstChar = charCodeAt(value, index);
    var isNegative = false;
    if (firstChar === Char$__init__impl__fq95zl(45)) {
      isNegative = true;
      index = index + 1 | 0;
    } else if (firstChar === Char$__init__impl__fq95zl(43)) {
      index = index + 1 | 0;
    }
    var hasSign = index > 0;
    var tmp;
    if (value.length <= index) {
      // Inline function 'kotlin.time.handleError' call
      var message_0 = 'No components';
      if (throwException)
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message_0);
      return Duration$Companion$getInstance().dc_1;
    } else {
      if (charCodeAt(value, index) === Char$__init__impl__fq95zl(80)) {
        tmp = parseIsoStringFormat(value, index + 1 | 0, throwException);
      } else {
        if (strictIso) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        } else {
          var tmp_0 = index;
          var tmp0 = value.length - index | 0;
          // Inline function 'kotlin.comparisons.maxOf' call
          var b = 'Infinity'.length;
          var tmp$ret$4 = Math.max(tmp0, b);
          if (regionMatches(value, tmp_0, 'Infinity', 0, tmp$ret$4, true)) {
            tmp = Duration$Companion$getInstance().ac_1;
          } else {
            tmp = parseDefaultStringFormat(value, index, hasSign, throwException);
          }
        }
      }
    }
    var result = tmp;
    return isNegative && !equals(result, Duration$Companion$getInstance().dc_1) ? Duration$unaryMinus_impl_qmjnd0(result) : result;
  }
  function durationOf(normalValue, unitDiscriminator) {
    var tmp = Duration$Companion$getInstance();
    // Inline function 'kotlin.Long.plus' call
    var this_0 = shiftLeft(normalValue, 1);
    var tmp$ret$0 = add(this_0, fromInt(unitDiscriminator));
    return tmp.ec(tmp$ret$0);
  }
  function durationOfNanosNormalized(nanos) {
    var tmp;
    if (compare(new Long(387905, -1073741824), nanos) <= 0 ? compare(nanos, new Long(-387905, 1073741823)) <= 0 : false) {
      tmp = durationOfNanos(nanos);
    } else {
      tmp = durationOfMillis(nanosToMillis(nanos));
    }
    return tmp;
  }
  function addMillisWithoutOverflow(_this__u8e3s4, other) {
    var tmp;
    // Inline function 'kotlin.time.isInfiniteMillis' call
    if (equalsLong(_this__u8e3s4, new Long(-1, 1073741823)) || equalsLong(_this__u8e3s4, new Long(1, -1073741824))) {
      var tmp_0;
      var tmp_1;
      // Inline function 'kotlin.time.isFiniteMillis' call
      if (compare(new Long(1, -1073741824), other) < 0 && compare(other, new Long(-1, 1073741823)) < 0) {
        tmp_1 = true;
      } else {
        // Inline function 'kotlin.time.sameSign' call
        tmp_1 = compare(bitwiseXor(_this__u8e3s4, other), new Long(0, 0)) >= 0;
      }
      if (tmp_1) {
        tmp_0 = _this__u8e3s4;
      } else {
        tmp_0 = new Long(-16162, 2147483647);
      }
      tmp = tmp_0;
    } else {
      // Inline function 'kotlin.time.isInfiniteMillis' call
      if (equalsLong(other, new Long(-1, 1073741823)) || equalsLong(other, new Long(1, -1073741824))) {
        tmp = other;
      } else {
        tmp = coerceIn(add(_this__u8e3s4, other), new Long(1, -1073741824), new Long(-1, 1073741823));
      }
    }
    return tmp;
  }
  function durationOfMillisNormalized(millis) {
    var tmp;
    if (compare(new Long(1108857478, -1074), millis) <= 0 ? compare(millis, new Long(-1108857478, 1073)) <= 0 : false) {
      tmp = durationOfNanos(millisToNanos(millis));
    } else {
      tmp = durationOfMillis(coerceIn(millis, new Long(1, -1073741824), new Long(-1, 1073741823)));
    }
    return tmp;
  }
  function nanosToMillis(nanos) {
    // Inline function 'kotlin.Long.div' call
    return divide(nanos, fromInt(1000000));
  }
  function millisToNanos(millis) {
    // Inline function 'kotlin.Long.times' call
    return multiply(millis, fromInt(1000000));
  }
  function durationOfNanos(normalNanos) {
    return Duration$Companion$getInstance().ec(shiftLeft(normalNanos, 1));
  }
  function parseIsoStringFormat(value, startIndex, throwException) {
    var index = startIndex;
    if (index === value.length) {
      // Inline function 'kotlin.time.handleError' call
      if (throwException)
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
      return Duration$Companion$getInstance().dc_1;
    }
    var totalMillis = new Long(0, 0);
    var totalNanos = new Long(0, 0);
    var isTimeComponent = false;
    var prevUnit = null;
    $l$loop: while (index < value.length) {
      var ch = charCodeAt(value, index);
      if (ch === Char$__init__impl__fq95zl(84)) {
        var tmp;
        if (isTimeComponent) {
          tmp = true;
        } else {
          index = index + 1 | 0;
          tmp = index === value.length;
        }
        if (tmp) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        isTimeComponent = true;
        continue $l$loop;
      }
      var longStartIndex = index;
      var sign;
      var tmp0 = LongParser$Companion$getInstance().ic_1;
      var tmp4 = index;
      var tmp$ret$2;
      $l$block: {
        // Inline function 'kotlin.time.LongParser.parse' call
        var sign_0 = 1;
        var index_0 = tmp4;
        if (LongParser$access$_get_allowSign__d63l78(tmp0)) {
          var firstChar = charCodeAt(value, index_0);
          if (firstChar === Char$__init__impl__fq95zl(45)) {
            sign_0 = -1;
            index_0 = index_0 + 1 | 0;
          } else if (firstChar === Char$__init__impl__fq95zl(43)) {
            index_0 = index_0 + 1 | 0;
          }
        }
        // Inline function 'kotlin.text.skipWhile' call
        var i = index_0;
        $l$loop_0: while (true) {
          var tmp_0;
          if (i < value.length) {
            tmp_0 = charCodeAt(value, i) === Char$__init__impl__fq95zl(48);
          } else {
            tmp_0 = false;
          }
          if (!tmp_0) {
            break $l$loop_0;
          }
          i = i + 1 | 0;
        }
        index_0 = i;
        var result = new Long(0, 0);
        $l$loop_1: while (index_0 < value.length) {
          var ch_0 = charCodeAt(value, index_0);
          if (!(Char$__init__impl__fq95zl(48) <= ch_0 ? ch_0 <= Char$__init__impl__fq95zl(57) : false))
            break $l$loop_1;
          var digit = Char$minus_impl_uffpsb(ch_0, Char$__init__impl__fq95zl(48));
          if (compare(result, LongParser$access$_get_overflowThreshold__b9d8j3(tmp0)) > 0 || (equalsLong(result, LongParser$access$_get_overflowThreshold__b9d8j3(tmp0)) && compare(fromInt(digit), LongParser$access$_get_lastDigitMax__9bcf79(tmp0)) > 0)) {
            // Inline function 'kotlin.text.skipWhile' call
            var i_0 = index_0;
            $l$loop_2: while (true) {
              var tmp_1;
              if (i_0 < value.length) {
                var it = charCodeAt(value, i_0);
                tmp_1 = Char$__init__impl__fq95zl(48) <= it ? it <= Char$__init__impl__fq95zl(57) : false;
              } else {
                tmp_1 = false;
              }
              if (!tmp_1) {
                break $l$loop_2;
              }
              i_0 = i_0 + 1 | 0;
            }
            index_0 = i_0;
            var tmp0_0 = index_0;
            var localSign = sign_0;
            index = tmp0_0;
            if (index === value.length || index === (longStartIndex + (ch === Char$__init__impl__fq95zl(45) || ch === Char$__init__impl__fq95zl(43) ? 1 : 0) | 0)) {
              // Inline function 'kotlin.time.handleError' call
              if (throwException)
                throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
              return Duration$Companion$getInstance().dc_1;
            }
            sign = localSign;
            tmp$ret$2 = LongParser$access$_get_overflowLimit__hgiocf(tmp0);
            break $l$block;
          }
          // Inline function 'kotlin.time.multiplyBy10' call
          var this_0 = result;
          // Inline function 'kotlin.Long.plus' call
          var this_1 = add(shiftLeft(this_0, 3), shiftLeft(this_0, 1));
          result = add(this_1, fromInt(digit));
          index_0 = index_0 + 1 | 0;
        }
        var tmp0_1 = index_0;
        var localSign_0 = sign_0;
        index = tmp0_1;
        if (index === value.length || index === (longStartIndex + (ch === Char$__init__impl__fq95zl(45) || ch === Char$__init__impl__fq95zl(43) ? 1 : 0) | 0)) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        sign = localSign_0;
        tmp$ret$2 = result;
      }
      var longValue = tmp$ret$2;
      if (charCodeAt(value, index) === Char$__init__impl__fq95zl(46)) {
        index = index + 1 | 0;
        // Inline function 'kotlin.time.FractionalParser.parse' call
        var index_1 = index;
        // Inline function 'kotlin.time.FractionalParser.parseDigits' call
        var startIndex_0 = index_1;
        var index_2 = startIndex_0;
        var tmp0_2 = index_2 + 6 | 0;
        // Inline function 'kotlin.comparisons.minOf' call
        var b = value.length;
        var endIndex = Math.min(tmp0_2, b);
        var result_0 = 0;
        $l$loop_3: while (index_2 < endIndex) {
          var ch_1 = charCodeAt(value, index_2);
          if (!(Char$__init__impl__fq95zl(48) <= ch_1 ? ch_1 <= Char$__init__impl__fq95zl(57) : false))
            break $l$loop_3;
          // Inline function 'kotlin.time.multiplyBy10' call
          var this_2 = result_0;
          result_0 = ((this_2 << 3) + (this_2 << 1) | 0) + Char$minus_impl_uffpsb(ch_1, Char$__init__impl__fq95zl(48)) | 0;
          index_2 = index_2 + 1 | 0;
        }
        // Inline function 'kotlin.repeat' call
        var times = 6 - (index_2 - startIndex_0 | 0) | 0;
        var inductionVariable = 0;
        if (inductionVariable < times)
          do {
            var index_3 = inductionVariable;
            inductionVariable = inductionVariable + 1 | 0;
            // Inline function 'kotlin.time.multiplyBy10' call
            var this_3 = result_0;
            result_0 = (this_3 << 3) + (this_3 << 1) | 0;
          }
           while (inductionVariable < times);
        index_1 = index_2;
        var highPrecisionDigits = result_0;
        // Inline function 'kotlin.time.FractionalParser.parseDigits' call
        var startIndex_1 = index_1;
        var index_4 = startIndex_1;
        var tmp0_3 = index_4 + 9 | 0;
        // Inline function 'kotlin.comparisons.minOf' call
        var b_0 = value.length;
        var endIndex_0 = Math.min(tmp0_3, b_0);
        var result_1 = 0;
        $l$loop_4: while (index_4 < endIndex_0) {
          var ch_2 = charCodeAt(value, index_4);
          if (!(Char$__init__impl__fq95zl(48) <= ch_2 ? ch_2 <= Char$__init__impl__fq95zl(57) : false))
            break $l$loop_4;
          // Inline function 'kotlin.time.multiplyBy10' call
          var this_4 = result_1;
          result_1 = ((this_4 << 3) + (this_4 << 1) | 0) + Char$minus_impl_uffpsb(ch_2, Char$__init__impl__fq95zl(48)) | 0;
          index_4 = index_4 + 1 | 0;
        }
        // Inline function 'kotlin.repeat' call
        var times_0 = 9 - (index_4 - startIndex_1 | 0) | 0;
        var inductionVariable_0 = 0;
        if (inductionVariable_0 < times_0)
          do {
            var index_5 = inductionVariable_0;
            inductionVariable_0 = inductionVariable_0 + 1 | 0;
            // Inline function 'kotlin.time.multiplyBy10' call
            var this_5 = result_1;
            result_1 = (this_5 << 3) + (this_5 << 1) | 0;
          }
           while (inductionVariable_0 < times_0);
        index_1 = index_4;
        var lowPrecisionDigits = result_1;
        // Inline function 'kotlin.text.skipWhile' call
        var i_1 = index_1;
        $l$loop_5: while (true) {
          var tmp_2;
          if (i_1 < value.length) {
            var it_0 = charCodeAt(value, i_1);
            tmp_2 = Char$__init__impl__fq95zl(48) <= it_0 ? it_0 <= Char$__init__impl__fq95zl(57) : false;
          } else {
            tmp_2 = false;
          }
          if (!tmp_2) {
            break $l$loop_5;
          }
          i_1 = i_1 + 1 | 0;
        }
        index_1 = i_1;
        var fractionEndIndex = index_1;
        if (fractionEndIndex === index || fractionEndIndex === value.length || !(charCodeAt(value, fractionEndIndex) === Char$__init__impl__fq95zl(83))) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        index = fractionEndIndex;
        var tmp0_4 = fromInt(highPrecisionDigits);
        // Inline function 'kotlin.Long.times' call
        var other = 1000000000;
        // Inline function 'kotlin.Long.plus' call
        var this_6 = multiply(tmp0_4, fromInt(other));
        var fractionValue = add(this_6, fromInt(lowPrecisionDigits));
        totalNanos = multiply(numberToLong(sign), fractionDigitsToNanos(fractionValue, DurationUnit$SECONDS$getInstance()));
      }
      var tmp0_elvis_lhs = isoDurationUnitByShortNameOrNull(value, index);
      var tmp_3;
      if (tmp0_elvis_lhs == null) {
        // Inline function 'kotlin.time.handleError' call
        var message = 'Unknown duration unit short name: ' + toString(charCodeAt(value, index));
        if (throwException)
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message);
        return Duration$Companion$getInstance().dc_1;
      } else {
        tmp_3 = tmp0_elvis_lhs;
      }
      var unit = tmp_3;
      if (!(prevUnit == null) && prevUnit.n2(unit) <= 0) {
        // Inline function 'kotlin.time.handleError' call
        var message_0 = 'Unexpected order of duration components';
        if (throwException)
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message_0);
        return Duration$Companion$getInstance().dc_1;
      }
      prevUnit = unit;
      if (unit.equals(DurationUnit$DAYS$getInstance())) {
        if (isTimeComponent) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        totalMillis = multiply(numberToLong(sign), convertDurationUnitToMilliseconds(longValue, unit));
      } else {
        if (!isTimeComponent) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        // Inline function 'kotlin.also' call
        var this_7 = addMillisWithoutOverflow(totalMillis, multiply(numberToLong(sign), convertDurationUnitToMilliseconds(longValue, unit)));
        if (equalsLong(this_7, new Long(-16162, 2147483647))) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        totalMillis = this_7;
      }
      index = index + 1 | 0;
    }
    return Duration$plus_impl_49wltv(toDuration(totalMillis, DurationUnit$MILLISECONDS$getInstance()), toDuration(totalNanos, DurationUnit$NANOSECONDS$getInstance()));
  }
  function parseDefaultStringFormat(value, startIndex, hasSign, throwException) {
    var index = startIndex;
    var length = value.length;
    var allowSpaces = !hasSign;
    if (hasSign && charCodeAt(value, index) === Char$__init__impl__fq95zl(40) && charCodeAt(value, length - 1 | 0) === Char$__init__impl__fq95zl(41)) {
      allowSpaces = true;
      index = index + 1 | 0;
      length = length - 1 | 0;
      if (index === length) {
        // Inline function 'kotlin.time.handleError' call
        var message = 'No components';
        if (throwException)
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message);
        return Duration$Companion$getInstance().dc_1;
      }
    }
    var totalMillis = new Long(0, 0);
    var totalNanos = new Long(0, 0);
    var prevUnit = null;
    var isFirstComponent = true;
    while (index < length) {
      if (!isFirstComponent && allowSpaces) {
        // Inline function 'kotlin.text.skipWhile' call
        var i = index;
        $l$loop: while (true) {
          var tmp;
          if (i < value.length) {
            tmp = charCodeAt(value, i) === Char$__init__impl__fq95zl(32);
          } else {
            tmp = false;
          }
          if (!tmp) {
            break $l$loop;
          }
          i = i + 1 | 0;
        }
        index = i;
      }
      isFirstComponent = false;
      var longStartIndex = index;
      var tmp0 = LongParser$Companion$getInstance().jc_1;
      var tmp4 = index;
      var tmp$ret$3;
      $l$block: {
        // Inline function 'kotlin.time.LongParser.parse' call
        var sign = 1;
        var index_0 = tmp4;
        if (LongParser$access$_get_allowSign__d63l78(tmp0)) {
          var firstChar = charCodeAt(value, index_0);
          if (firstChar === Char$__init__impl__fq95zl(45)) {
            sign = -1;
            index_0 = index_0 + 1 | 0;
          } else if (firstChar === Char$__init__impl__fq95zl(43)) {
            index_0 = index_0 + 1 | 0;
          }
        }
        // Inline function 'kotlin.text.skipWhile' call
        var i_0 = index_0;
        $l$loop_0: while (true) {
          var tmp_0;
          if (i_0 < value.length) {
            tmp_0 = charCodeAt(value, i_0) === Char$__init__impl__fq95zl(48);
          } else {
            tmp_0 = false;
          }
          if (!tmp_0) {
            break $l$loop_0;
          }
          i_0 = i_0 + 1 | 0;
        }
        index_0 = i_0;
        var result = new Long(0, 0);
        $l$loop_1: while (index_0 < value.length) {
          var ch = charCodeAt(value, index_0);
          if (!(Char$__init__impl__fq95zl(48) <= ch ? ch <= Char$__init__impl__fq95zl(57) : false))
            break $l$loop_1;
          var digit = Char$minus_impl_uffpsb(ch, Char$__init__impl__fq95zl(48));
          if (compare(result, LongParser$access$_get_overflowThreshold__b9d8j3(tmp0)) > 0 || (equalsLong(result, LongParser$access$_get_overflowThreshold__b9d8j3(tmp0)) && compare(fromInt(digit), LongParser$access$_get_lastDigitMax__9bcf79(tmp0)) > 0)) {
            // Inline function 'kotlin.text.skipWhile' call
            var i_1 = index_0;
            $l$loop_2: while (true) {
              var tmp_1;
              if (i_1 < value.length) {
                var it = charCodeAt(value, i_1);
                tmp_1 = Char$__init__impl__fq95zl(48) <= it ? it <= Char$__init__impl__fq95zl(57) : false;
              } else {
                tmp_1 = false;
              }
              if (!tmp_1) {
                break $l$loop_2;
              }
              i_1 = i_1 + 1 | 0;
            }
            index_0 = i_1;
            var tmp0_0 = index_0;
            if (tmp0_0 === longStartIndex || tmp0_0 === length || true) {
              // Inline function 'kotlin.time.handleError' call
              if (throwException)
                throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
              return Duration$Companion$getInstance().dc_1;
            }
            index = tmp0_0;
            tmp$ret$3 = LongParser$access$_get_overflowLimit__hgiocf(tmp0);
            break $l$block;
          }
          // Inline function 'kotlin.time.multiplyBy10' call
          var this_0 = result;
          // Inline function 'kotlin.Long.plus' call
          var this_1 = add(shiftLeft(this_0, 3), shiftLeft(this_0, 1));
          result = add(this_1, fromInt(digit));
          index_0 = index_0 + 1 | 0;
        }
        var tmp0_1 = index_0;
        if (tmp0_1 === longStartIndex || tmp0_1 === length || false) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        index = tmp0_1;
        tmp$ret$3 = result;
      }
      var longValue = tmp$ret$3;
      var hasFractionalPart = charCodeAt(value, index) === Char$__init__impl__fq95zl(46);
      var fractionStartIndex;
      var fractionValue;
      if (hasFractionalPart) {
        fractionStartIndex = index;
        index = index + 1 | 0;
        // Inline function 'kotlin.time.FractionalParser.parse' call
        var index_1 = index;
        // Inline function 'kotlin.time.FractionalParser.parseDigits' call
        var startIndex_0 = index_1;
        var index_2 = startIndex_0;
        var tmp0_2 = index_2 + 6 | 0;
        // Inline function 'kotlin.comparisons.minOf' call
        var b = value.length;
        var endIndex = Math.min(tmp0_2, b);
        var result_0 = 0;
        $l$loop_3: while (index_2 < endIndex) {
          var ch_0 = charCodeAt(value, index_2);
          if (!(Char$__init__impl__fq95zl(48) <= ch_0 ? ch_0 <= Char$__init__impl__fq95zl(57) : false))
            break $l$loop_3;
          // Inline function 'kotlin.time.multiplyBy10' call
          var this_2 = result_0;
          result_0 = ((this_2 << 3) + (this_2 << 1) | 0) + Char$minus_impl_uffpsb(ch_0, Char$__init__impl__fq95zl(48)) | 0;
          index_2 = index_2 + 1 | 0;
        }
        // Inline function 'kotlin.repeat' call
        var times = 6 - (index_2 - startIndex_0 | 0) | 0;
        var inductionVariable = 0;
        if (inductionVariable < times)
          do {
            var index_3 = inductionVariable;
            inductionVariable = inductionVariable + 1 | 0;
            // Inline function 'kotlin.time.multiplyBy10' call
            var this_3 = result_0;
            result_0 = (this_3 << 3) + (this_3 << 1) | 0;
          }
           while (inductionVariable < times);
        index_1 = index_2;
        var highPrecisionDigits = result_0;
        // Inline function 'kotlin.time.FractionalParser.parseDigits' call
        var startIndex_1 = index_1;
        var index_4 = startIndex_1;
        var tmp0_3 = index_4 + 9 | 0;
        // Inline function 'kotlin.comparisons.minOf' call
        var b_0 = value.length;
        var endIndex_0 = Math.min(tmp0_3, b_0);
        var result_1 = 0;
        $l$loop_4: while (index_4 < endIndex_0) {
          var ch_1 = charCodeAt(value, index_4);
          if (!(Char$__init__impl__fq95zl(48) <= ch_1 ? ch_1 <= Char$__init__impl__fq95zl(57) : false))
            break $l$loop_4;
          // Inline function 'kotlin.time.multiplyBy10' call
          var this_4 = result_1;
          result_1 = ((this_4 << 3) + (this_4 << 1) | 0) + Char$minus_impl_uffpsb(ch_1, Char$__init__impl__fq95zl(48)) | 0;
          index_4 = index_4 + 1 | 0;
        }
        // Inline function 'kotlin.repeat' call
        var times_0 = 9 - (index_4 - startIndex_1 | 0) | 0;
        var inductionVariable_0 = 0;
        if (inductionVariable_0 < times_0)
          do {
            var index_5 = inductionVariable_0;
            inductionVariable_0 = inductionVariable_0 + 1 | 0;
            // Inline function 'kotlin.time.multiplyBy10' call
            var this_5 = result_1;
            result_1 = (this_5 << 3) + (this_5 << 1) | 0;
          }
           while (inductionVariable_0 < times_0);
        index_1 = index_4;
        var lowPrecisionDigits = result_1;
        // Inline function 'kotlin.text.skipWhile' call
        var i_2 = index_1;
        $l$loop_5: while (true) {
          var tmp_2;
          if (i_2 < value.length) {
            var it_0 = charCodeAt(value, i_2);
            tmp_2 = Char$__init__impl__fq95zl(48) <= it_0 ? it_0 <= Char$__init__impl__fq95zl(57) : false;
          } else {
            tmp_2 = false;
          }
          if (!tmp_2) {
            break $l$loop_5;
          }
          i_2 = i_2 + 1 | 0;
        }
        index_1 = i_2;
        var fractionEndIndex = index_1;
        if (fractionEndIndex === index || fractionEndIndex === length) {
          // Inline function 'kotlin.time.handleError' call
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('');
          return Duration$Companion$getInstance().dc_1;
        }
        index = fractionEndIndex;
        var tmp0_4 = fromInt(highPrecisionDigits);
        // Inline function 'kotlin.Long.times' call
        var other = 1000000000;
        // Inline function 'kotlin.Long.plus' call
        var this_6 = multiply(tmp0_4, fromInt(other));
        fractionValue = add(this_6, fromInt(lowPrecisionDigits));
      } else {
        fractionStartIndex = -1;
        fractionValue = new Long(0, 0);
      }
      var tmp0_elvis_lhs = defaultDurationUnitByShortNameOrNull(value, index);
      var tmp_3;
      if (tmp0_elvis_lhs == null) {
        // Inline function 'kotlin.time.handleError' call
        var message_0 = 'Unknown duration unit short name: ' + toString(charCodeAt(value, index));
        if (throwException)
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message_0);
        return Duration$Companion$getInstance().dc_1;
      } else {
        tmp_3 = tmp0_elvis_lhs;
      }
      var unit = tmp_3;
      if (!(prevUnit == null) && prevUnit.n2(unit) <= 0) {
        // Inline function 'kotlin.time.handleError' call
        var message_1 = 'Unexpected order of duration components';
        if (throwException)
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message_1);
        return Duration$Companion$getInstance().dc_1;
      }
      prevUnit = unit;
      switch (unit.m2_1) {
        case 1:
          totalMillis = add(totalMillis, divide(longValue, new Long(1000, 0)));
          var tmp_4 = totalMillis;
          // Inline function 'kotlin.Long.div' call

          var this_7 = new Long(-387905, 1073741823);
          var tmp$ret$37 = divide(this_7, fromInt(1000000));
          if (compare(tmp_4, tmp$ret$37) <= 0) {
            totalNanos = multiply(modulo(longValue, new Long(1000, 0)), new Long(1000, 0));
          }

          break;
        case 0:
          var tmp_5 = totalMillis;
          // Inline function 'kotlin.Long.div' call

          var tmp$ret$38 = divide(longValue, fromInt(1000000));
          totalMillis = add(tmp_5, tmp$ret$38);
          var tmp_6 = totalNanos;
          // Inline function 'kotlin.Long.rem' call

          var tmp$ret$39 = modulo(longValue, fromInt(1000000));
          totalNanos = add(tmp_6, tmp$ret$39);
          break;
        default:
          totalMillis = addMillisWithoutOverflow(totalMillis, convertDurationUnitToMilliseconds(longValue, unit));
          break;
      }
      index = index + get_shortNameLength(unit) | 0;
      if (hasFractionalPart) {
        if (index < length) {
          // Inline function 'kotlin.time.handleError' call
          var message_2 = 'Fractional component must be last';
          if (throwException)
            throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(message_2);
          return Duration$Companion$getInstance().dc_1;
        }
        totalNanos = add(totalNanos, unit.n2(DurationUnit$MINUTES$getInstance()) >= 0 && (index - fractionStartIndex | 0) > 15 ? parseFractionFallback(value, fractionStartIndex, index - get_shortNameLength(unit) | 0, unit) : fractionDigitsToNanos(fractionValue, unit));
      }
    }
    return Duration$plus_impl_49wltv(toDuration(totalMillis, DurationUnit$MILLISECONDS$getInstance()), toDuration(totalNanos, DurationUnit$NANOSECONDS$getInstance()));
  }
  var LongParser$Companion$instance;
  function LongParser$Companion$getInstance() {
    LongParser$static_init();
    return LongParser$Companion$instance;
  }
  var LongParser$static_init_state;
  function LongParser$static_init() {
    var state = LongParser$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(LongParser);
    }
    LongParser$static_init_state = 0;
    try {
      if (LongParser$Companion$instance == null)
        new LongParser$Companion();
    } catch ($p) {
      var reason = $p;
      LongParser$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function LongParser$Companion() {
    LongParser$Companion$instance = this;
    this.ic_1 = new LongParser(new Long(-1, 1073741823), true);
    this.jc_1 = new LongParser(new Long(-1, 2147483647), false);
  }
  function LongParser$access$_get_overflowLimit__hgiocf($this) {
    LongParser$static_init();
    return $this.kc_1;
  }
  function LongParser$access$_get_allowSign__d63l78($this) {
    LongParser$static_init();
    return $this.lc_1;
  }
  function LongParser$access$_get_overflowThreshold__b9d8j3($this) {
    LongParser$static_init();
    return $this.mc_1;
  }
  function LongParser$access$_get_lastDigitMax__9bcf79($this) {
    LongParser$static_init();
    return $this.nc_1;
  }
  function LongParser(overflowLimit, allowSign) {
    LongParser$Companion$getInstance();
    LongParser$static_init();
    this.kc_1 = overflowLimit;
    this.lc_1 = allowSign;
    // Inline function 'kotlin.Long.div' call
    var this_0 = this.kc_1;
    this.mc_1 = divide(this_0, fromInt(10));
    // Inline function 'kotlin.Long.rem' call
    var this_1 = this.kc_1;
    this.nc_1 = modulo(this_1, fromInt(10));
  }
  var FractionalParser$instance;
  function FractionalParser() {
  }
  function fractionDigitsToNanos(_this__u8e3s4, unit) {
    // Inline function 'kotlin.Long.times' call
    var other = get_fractionMultiplier(unit);
    var tmp$ret$0 = toNumber(_this__u8e3s4) * other;
    return roundToLong(tmp$ret$0);
  }
  function isoDurationUnitByShortNameOrNull(_this__u8e3s4, start) {
    var tmp0_subject = charCodeAt(_this__u8e3s4, start);
    return tmp0_subject === Char$__init__impl__fq95zl(68) ? DurationUnit$DAYS$getInstance() : tmp0_subject === Char$__init__impl__fq95zl(72) ? DurationUnit$HOURS$getInstance() : tmp0_subject === Char$__init__impl__fq95zl(77) ? DurationUnit$MINUTES$getInstance() : tmp0_subject === Char$__init__impl__fq95zl(83) ? DurationUnit$SECONDS$getInstance() : null;
  }
  function defaultDurationUnitByShortNameOrNull(_this__u8e3s4, start) {
    var first = charCodeAt(_this__u8e3s4, start);
    var second = start < get_lastIndex_3(_this__u8e3s4) ? charCodeAt(_this__u8e3s4, start + 1 | 0) : Char$__init__impl__fq95zl(0);
    return first === Char$__init__impl__fq95zl(100) ? DurationUnit$DAYS$getInstance() : first === Char$__init__impl__fq95zl(104) ? DurationUnit$HOURS$getInstance() : first === Char$__init__impl__fq95zl(115) ? DurationUnit$SECONDS$getInstance() : first === Char$__init__impl__fq95zl(109) ? second === Char$__init__impl__fq95zl(115) ? DurationUnit$MILLISECONDS$getInstance() : DurationUnit$MINUTES$getInstance() : first === Char$__init__impl__fq95zl(117) ? second === Char$__init__impl__fq95zl(115) ? DurationUnit$MICROSECONDS$getInstance() : null : first === Char$__init__impl__fq95zl(110) ? second === Char$__init__impl__fq95zl(115) ? DurationUnit$NANOSECONDS$getInstance() : null : null;
  }
  function get_shortNameLength(_this__u8e3s4) {
    switch (_this__u8e3s4.m2_1) {
      case 2:
      case 1:
      case 0:
        return 2;
      default:
        return 1;
    }
  }
  function parseFractionFallback(_this__u8e3s4, startIndex, endIndex, unit) {
    return roundToLong(toDouble(substring_0(_this__u8e3s4, startIndex, endIndex)) * toNumber(get_fallbackFractionMultiplier(unit)));
  }
  function get_fractionMultiplier(_this__u8e3s4) {
    switch (_this__u8e3s4.m2_1) {
      case 0:
        var tmp = 1.0E-15;
        break;
      case 1:
        tmp = 1.0E-12;
        break;
      case 2:
        tmp = 1.0E-9;
        break;
      case 3:
        tmp = 1.0E-6;
        break;
      case 4:
        tmp = 6.0E-5;
        break;
      case 5:
        tmp = 0.0036;
        break;
      case 6:
        tmp = 0.0864;
        break;
      default:
        // Inline function 'kotlin.error' call

        var message = 'Unknown unit: ' + _this__u8e3s4.toString();
        throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
    }
    return tmp;
  }
  function get_fallbackFractionMultiplier(_this__u8e3s4) {
    switch (_this__u8e3s4.m2_1) {
      case 4:
        var tmp = new Long(-129542144, 13);
        break;
      case 5:
        tmp = new Long(817405952, 838);
        break;
      case 6:
        tmp = new Long(-1857093632, 20116);
        break;
      default:
        // Inline function 'kotlin.error' call

        var message = 'Invalid unit: ' + _this__u8e3s4.toString() + ' for fallback fraction multiplier';
        throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
    }
    return tmp;
  }
  function convertDurationUnitToMilliseconds(value, unit) {
    return multiplyNonNegativeWithoutOverflow(value, get_millisMultiplier(unit));
  }
  function multiplyNonNegativeWithoutOverflow(_this__u8e3s4, other) {
    var tmp;
    if (equalsLong(_this__u8e3s4, new Long(0, 0))) {
      tmp = new Long(0, 0);
    } else if (equalsLong(_this__u8e3s4, new Long(1, 0))) {
      tmp = coerceAtMost_0(other, new Long(-1, 1073741823));
    } else if (equalsLong(other, new Long(1, 0))) {
      tmp = coerceAtMost_0(_this__u8e3s4, new Long(-1, 1073741823));
    } else {
      var bitSum = (128 - countLeadingZeroBits(_this__u8e3s4) | 0) - countLeadingZeroBits(other) | 0;
      tmp = bitSum < 63 ? multiply(_this__u8e3s4, other) : bitSum > 63 ? new Long(-1, 1073741823) : coerceAtMost_0(multiply(_this__u8e3s4, other), new Long(-1, 1073741823));
    }
    return tmp;
  }
  function get_millisMultiplier(_this__u8e3s4) {
    switch (_this__u8e3s4.m2_1) {
      case 6:
        var tmp = new Long(86400000, 0);
        break;
      case 5:
        tmp = new Long(3600000, 0);
        break;
      case 4:
        tmp = new Long(60000, 0);
        break;
      case 3:
        tmp = new Long(1000, 0);
        break;
      case 2:
        tmp = new Long(1, 0);
        break;
      default:
        // Inline function 'kotlin.error' call

        var message = 'Wrong unit for millisMultiplier: ' + _this__u8e3s4.toString();
        throw IllegalStateException$IllegalStateException_init_$Create$_0(toString_1(message));
    }
    return tmp;
  }
  function get_POWERS_OF_TEN() {
    _init_properties_Instant_kt__2myitt();
    return POWERS_OF_TEN;
  }
  var POWERS_OF_TEN;
  function get_asciiDigitPositionsInIsoStringAfterYear() {
    _init_properties_Instant_kt__2myitt();
    return asciiDigitPositionsInIsoStringAfterYear;
  }
  var asciiDigitPositionsInIsoStringAfterYear;
  function get_colonsInIsoOffsetString() {
    _init_properties_Instant_kt__2myitt();
    return colonsInIsoOffsetString;
  }
  var colonsInIsoOffsetString;
  function get_asciiDigitsInIsoOffsetString() {
    _init_properties_Instant_kt__2myitt();
    return asciiDigitsInIsoOffsetString;
  }
  var asciiDigitsInIsoOffsetString;
  var Instant$Companion$instance;
  function Instant$Companion$getInstance() {
    Instant$static_init();
    return Instant$Companion$instance;
  }
  var Instant$static_init_state;
  function Instant$static_init() {
    var state = Instant$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Instant);
    }
    Instant$static_init_state = 0;
    try {
      if (Instant$Companion$instance == null)
        new Instant$Companion();
    } catch ($p) {
      var reason = $p;
      Instant$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function Instant$Companion() {
    Instant$Companion$instance = this;
    this.oc_1 = new Instant(new Long(342103040, -7347440), 0);
    this.pc_1 = new Instant(new Long(-90867457, 7347410), 999999999);
  }
  protoOf(Instant$Companion).qc = function (epochSeconds, nanosecondAdjustment) {
    // Inline function 'kotlin.floorDiv' call
    var other = new Long(1000000000, 0);
    var q = divide(nanosecondAdjustment, other);
    if (compare(bitwiseXor(nanosecondAdjustment, other), new Long(0, 0)) < 0 && !equalsLong(multiply(q, other), nanosecondAdjustment)) {
      var _unary__edvuaz = q;
      q = subtract(_unary__edvuaz, get_ONE());
    }
    // Inline function 'kotlin.time.safeAddOrElse' call
    var b = q;
    var sum = add(epochSeconds, b);
    if (compare(bitwiseXor(epochSeconds, sum), new Long(0, 0)) < 0 && compare(bitwiseXor(epochSeconds, b), new Long(0, 0)) >= 0) {
      return compare(epochSeconds, new Long(0, 0)) > 0 ? Instant$Companion$getInstance().pc_1 : Instant$Companion$getInstance().oc_1;
    }
    var seconds = sum;
    var tmp;
    if (compare(seconds, new Long(342103040, -7347440)) < 0) {
      tmp = this.oc_1;
    } else if (compare(seconds, new Long(-90867457, 7347410)) > 0) {
      tmp = this.pc_1;
    } else {
      // Inline function 'kotlin.mod' call
      var other_0 = new Long(1000000000, 0);
      var r = modulo(nanosecondAdjustment, other_0);
      var tmp$ret$3 = add(r, bitwiseAnd(other_0, shiftRight(bitwiseAnd(bitwiseXor(r, other_0), bitwiseOr(r, negate(r))), 63)));
      var nanoseconds = convertToInt(tmp$ret$3);
      tmp = new Instant(seconds, nanoseconds);
    }
    return tmp;
  };
  protoOf(Instant$Companion).rc = function (epochSeconds, nanosecondAdjustment) {
    return this.qc(epochSeconds, fromInt(nanosecondAdjustment));
  };
  protoOf(Instant$Companion).sc = function (input) {
    return parseIso(input).tc();
  };
  function Instant(epochSeconds, nanosecondsOfSecond) {
    Instant$Companion$getInstance();
    Instant$static_init();
    this.uc_1 = epochSeconds;
    this.vc_1 = nanosecondsOfSecond;
    var containsArg = this.uc_1;
    // Inline function 'kotlin.require' call
    if (!(compare(new Long(342103040, -7347440), containsArg) <= 0 ? compare(containsArg, new Long(-90867457, 7347410)) <= 0 : false)) {
      var message = 'Instant exceeds minimum or maximum instant';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0(toString_1(message));
    }
  }
  protoOf(Instant).wc = function (other) {
    var s = this.uc_1.u2(other.uc_1);
    if (!(s === 0)) {
      return s;
    }
    return compareTo(this.vc_1, other.vc_1);
  };
  protoOf(Instant).d = function (other) {
    var tmp = ensureNotNull(other);
    return this.wc(tmp instanceof Instant ? tmp : THROW_CCE());
  };
  protoOf(Instant).equals = function (other) {
    var tmp;
    if (this === other) {
      tmp = true;
    } else {
      var tmp_0;
      var tmp_1;
      if (other instanceof Instant) {
        tmp_1 = equalsLong(this.uc_1, other.uc_1);
      } else {
        tmp_1 = false;
      }
      if (tmp_1) {
        tmp_0 = this.vc_1 === other.vc_1;
      } else {
        tmp_0 = false;
      }
      tmp = tmp_0;
    }
    return tmp;
  };
  protoOf(Instant).hashCode = function () {
    return this.uc_1.hashCode() + imul(51, this.vc_1) | 0;
  };
  protoOf(Instant).toString = function () {
    return formatIso(this);
  };
  function formatIso(instant) {
    _init_properties_Instant_kt__2myitt();
    // Inline function 'kotlin.text.buildString' call
    // Inline function 'kotlin.apply' call
    var this_0 = StringBuilder$StringBuilder_init_$Create$_0();
    var ldt = UnboundLocalDateTime$Companion$instance.xc(instant);
    var number = ldt.yc_1;
    // Inline function 'kotlin.math.absoluteValue' call
    if (abs_0(number) < 1000) {
      var innerBuilder = StringBuilder$StringBuilder_init_$Create$_0();
      if (number >= 0) {
        // Inline function 'kotlin.text.deleteAt' call
        innerBuilder.p9(number + 10000 | 0).u9(0);
      } else {
        // Inline function 'kotlin.text.deleteAt' call
        innerBuilder.p9(number - 10000 | 0).u9(1);
      }
      this_0.x(innerBuilder);
    } else {
      if (number >= 10000) {
        this_0.s(Char$__init__impl__fq95zl(43));
      }
      this_0.p9(number);
    }
    this_0.s(Char$__init__impl__fq95zl(45));
    formatIso$appendTwoDigits(this_0, this_0, ldt.zc_1);
    this_0.s(Char$__init__impl__fq95zl(45));
    formatIso$appendTwoDigits(this_0, this_0, ldt.ad_1);
    this_0.s(Char$__init__impl__fq95zl(84));
    formatIso$appendTwoDigits(this_0, this_0, ldt.bd_1);
    this_0.s(Char$__init__impl__fq95zl(58));
    formatIso$appendTwoDigits(this_0, this_0, ldt.cd_1);
    this_0.s(Char$__init__impl__fq95zl(58));
    formatIso$appendTwoDigits(this_0, this_0, ldt.dd_1);
    if (!(ldt.ed_1 === 0)) {
      this_0.s(Char$__init__impl__fq95zl(46));
      var zerosToStrip = 0;
      while ((ldt.ed_1 % get_POWERS_OF_TEN()[zerosToStrip + 1 | 0] | 0) === 0) {
        zerosToStrip = zerosToStrip + 1 | 0;
      }
      zerosToStrip = zerosToStrip - (zerosToStrip % 3 | 0) | 0;
      var numberToOutput = ldt.ed_1 / get_POWERS_OF_TEN()[zerosToStrip] | 0;
      this_0.q(substring((numberToOutput + get_POWERS_OF_TEN()[9 - zerosToStrip | 0] | 0).toString(), 1));
    }
    this_0.s(Char$__init__impl__fq95zl(90));
    return this_0.toString();
  }
  function InstantParseResult$Success(epochSeconds, nanosecondsOfSecond) {
    this.fd_1 = epochSeconds;
    this.gd_1 = nanosecondsOfSecond;
  }
  protoOf(InstantParseResult$Success).tc = function () {
    if (compare(this.fd_1, Instant$Companion$getInstance().oc_1.uc_1) < 0 || compare(this.fd_1, Instant$Companion$getInstance().pc_1.uc_1) > 0)
      throw new InstantFormatException('The parsed date is outside the range representable by Instant (Unix epoch second ' + this.fd_1.toString() + ')');
    return Instant$Companion$getInstance().rc(this.fd_1, this.gd_1);
  };
  function InstantParseResult$Failure(error, input) {
    this.hd_1 = error;
    this.id_1 = input;
  }
  protoOf(InstantParseResult$Failure).tc = function () {
    throw new InstantFormatException(this.hd_1 + ' when parsing an Instant from "' + truncateForErrorMessage(this.id_1, 64) + '"');
  };
  function parseIso(isoString) {
    _init_properties_Instant_kt__2myitt();
    var s = isoString;
    var i = 0;
    // Inline function 'kotlin.text.isEmpty' call
    if (charSequenceLength(s) === 0) {
      return new InstantParseResult$Failure('An empty string is not a valid Instant', isoString);
    }
    var c = charSequenceGet(s, i);
    var tmp;
    if (c === Char$__init__impl__fq95zl(43) || c === Char$__init__impl__fq95zl(45)) {
      i = i + 1 | 0;
      tmp = c;
    } else {
      tmp = Char$__init__impl__fq95zl(32);
    }
    var yearSign = tmp;
    var yearStart = i;
    var absYear = 0;
    $l$loop: while (true) {
      var tmp_0;
      if (i < charSequenceLength(s)) {
        var containsArg = charSequenceGet(s, i);
        tmp_0 = Char$__init__impl__fq95zl(48) <= containsArg ? containsArg <= Char$__init__impl__fq95zl(57) : false;
      } else {
        tmp_0 = false;
      }
      if (!tmp_0) {
        break $l$loop;
      }
      absYear = imul(absYear, 10) + Char$minus_impl_uffpsb(charSequenceGet(s, i), Char$__init__impl__fq95zl(48)) | 0;
      i = i + 1 | 0;
    }
    var yearStrLength = i - yearStart | 0;
    var tmp_1;
    if (yearStrLength > 10) {
      return parseIso$parseFailure(isoString, 'Expected at most 10 digits for the year number, got ' + yearStrLength + ' digits');
    } else if (yearStrLength === 10 && Char$compareTo_impl_dm7mnv(charSequenceGet(s, yearStart), Char$__init__impl__fq95zl(50)) >= 0) {
      return parseIso$parseFailure(isoString, 'Expected at most 9 digits for the year number or year 1000000000, got ' + yearStrLength + ' digits');
    } else if (yearStrLength < 4) {
      return parseIso$parseFailure(isoString, 'The year number must be padded to 4 digits, got ' + yearStrLength + ' digits');
    } else {
      if (yearSign === Char$__init__impl__fq95zl(43) && yearStrLength === 4) {
        return parseIso$parseFailure(isoString, "The '+' sign at the start is only valid for year numbers longer than 4 digits");
      }
      if (yearSign === Char$__init__impl__fq95zl(32) && !(yearStrLength === 4)) {
        return parseIso$parseFailure(isoString, "A '+' or '-' sign is required for year numbers longer than 4 digits");
      }
      tmp_1 = yearSign === Char$__init__impl__fq95zl(45) ? -absYear | 0 : absYear;
    }
    var year = tmp_1;
    if (charSequenceLength(s) < (i + 16 | 0)) {
      return parseIso$parseFailure(isoString, 'The input string is too short');
    }
    var tmp_2 = i;
    var tmp0_safe_receiver = parseIso$expect(isoString, "'-'", tmp_2, parseIso$lambda);
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp0_safe_receiver;
    }
    var tmp_3 = i + 3 | 0;
    var tmp1_safe_receiver = parseIso$expect(isoString, "'-'", tmp_3, parseIso$lambda_0);
    if (tmp1_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp1_safe_receiver;
    }
    var tmp_4 = i + 6 | 0;
    var tmp2_safe_receiver = parseIso$expect(isoString, "'T' or 't'", tmp_4, parseIso$lambda_1);
    if (tmp2_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp2_safe_receiver;
    }
    var tmp_5 = i + 9 | 0;
    var tmp3_safe_receiver = parseIso$expect(isoString, "':'", tmp_5, parseIso$lambda_2);
    if (tmp3_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp3_safe_receiver;
    }
    var tmp_6 = i + 12 | 0;
    var tmp4_safe_receiver = parseIso$expect(isoString, "':'", tmp_6, parseIso$lambda_3);
    if (tmp4_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      return tmp4_safe_receiver;
    }
    var indexedObject = get_asciiDigitPositionsInIsoStringAfterYear();
    var inductionVariable = 0;
    var last = indexedObject.length;
    while (inductionVariable < last) {
      var j = indexedObject[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      var tmp_7 = i + j | 0;
      var tmp5_safe_receiver = parseIso$expect(isoString, 'an ASCII digit', tmp_7, parseIso$lambda_4);
      if (tmp5_safe_receiver == null)
        null;
      else {
        // Inline function 'kotlin.let' call
        return tmp5_safe_receiver;
      }
    }
    var month = parseIso$twoDigitNumber(s, i + 1 | 0);
    var day = parseIso$twoDigitNumber(s, i + 4 | 0);
    var hour = parseIso$twoDigitNumber(s, i + 7 | 0);
    var minute = parseIso$twoDigitNumber(s, i + 10 | 0);
    var second = parseIso$twoDigitNumber(s, i + 13 | 0);
    var tmp_8;
    if (charSequenceGet(s, i + 15 | 0) === Char$__init__impl__fq95zl(46)) {
      var fractionStart = i + 16 | 0;
      i = fractionStart;
      var fraction = 0;
      $l$loop_0: while (true) {
        var tmp_9;
        if (i < charSequenceLength(s)) {
          var containsArg_0 = charSequenceGet(s, i);
          tmp_9 = Char$__init__impl__fq95zl(48) <= containsArg_0 ? containsArg_0 <= Char$__init__impl__fq95zl(57) : false;
        } else {
          tmp_9 = false;
        }
        if (!tmp_9) {
          break $l$loop_0;
        }
        fraction = imul(fraction, 10) + Char$minus_impl_uffpsb(charSequenceGet(s, i), Char$__init__impl__fq95zl(48)) | 0;
        i = i + 1 | 0;
      }
      var fractionStrLength = i - fractionStart | 0;
      var tmp_10;
      if (1 <= fractionStrLength ? fractionStrLength <= 9 : false) {
        tmp_10 = imul(fraction, get_POWERS_OF_TEN()[9 - fractionStrLength | 0]);
      } else {
        return parseIso$parseFailure(isoString, '1..9 digits are supported for the fraction of the second, got ' + fractionStrLength + ' digits');
      }
      tmp_8 = tmp_10;
    } else {
      i = i + 15 | 0;
      tmp_8 = 0;
    }
    var nanosecond = tmp_8;
    if (i >= charSequenceLength(s)) {
      return parseIso$parseFailure(isoString, 'The UTC offset at the end of the string is missing');
    }
    var sign = charSequenceGet(s, i);
    var tmp_11;
    if (sign === Char$__init__impl__fq95zl(122) || sign === Char$__init__impl__fq95zl(90)) {
      var tmp_12;
      if (charSequenceLength(s) === (i + 1 | 0)) {
        tmp_12 = 0;
      } else {
        return parseIso$parseFailure(isoString, 'Extra text after the instant at position ' + (i + 1 | 0));
      }
      tmp_11 = tmp_12;
    } else if (sign === Char$__init__impl__fq95zl(45) || sign === Char$__init__impl__fq95zl(43)) {
      var offsetStrLength = charSequenceLength(s) - i | 0;
      if (offsetStrLength > 9) {
        // Inline function 'kotlin.text.substring' call
        var startIndex = i;
        var endIndex = charSequenceLength(s);
        var tmp$ret$13 = toString_1(charSequenceSubSequence(s, startIndex, endIndex));
        return parseIso$parseFailure(isoString, 'The UTC offset string "' + truncateForErrorMessage(tmp$ret$13, 16) + '" is too long');
      }
      if (!((offsetStrLength % 3 | 0) === 0)) {
        // Inline function 'kotlin.text.substring' call
        var startIndex_0 = i;
        var endIndex_0 = charSequenceLength(s);
        var tmp$ret$14 = toString_1(charSequenceSubSequence(s, startIndex_0, endIndex_0));
        return parseIso$parseFailure(isoString, 'Invalid UTC offset string "' + tmp$ret$14 + '"');
      }
      var indexedObject_0 = get_colonsInIsoOffsetString();
      var inductionVariable_0 = 0;
      var last_0 = indexedObject_0.length;
      $l$loop_1: while (inductionVariable_0 < last_0) {
        var j_0 = indexedObject_0[inductionVariable_0];
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        if ((i + j_0 | 0) >= charSequenceLength(s))
          break $l$loop_1;
        if (!(charSequenceGet(s, i + j_0 | 0) === Char$__init__impl__fq95zl(58)))
          return parseIso$parseFailure(isoString, "Expected ':' at index " + (i + j_0 | 0) + ", got '" + toString(charSequenceGet(s, i + j_0 | 0)) + "'");
      }
      var indexedObject_1 = get_asciiDigitsInIsoOffsetString();
      var inductionVariable_1 = 0;
      var last_1 = indexedObject_1.length;
      $l$loop_2: while (inductionVariable_1 < last_1) {
        var j_1 = indexedObject_1[inductionVariable_1];
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        if ((i + j_1 | 0) >= charSequenceLength(s))
          break $l$loop_2;
        var containsArg_1 = charSequenceGet(s, i + j_1 | 0);
        if (!(Char$__init__impl__fq95zl(48) <= containsArg_1 ? containsArg_1 <= Char$__init__impl__fq95zl(57) : false))
          return parseIso$parseFailure(isoString, 'Expected an ASCII digit at index ' + (i + j_1 | 0) + ", got '" + toString(charSequenceGet(s, i + j_1 | 0)) + "'");
      }
      var offsetHour = parseIso$twoDigitNumber(s, i + 1 | 0);
      var tmp_13;
      if (offsetStrLength > 3) {
        tmp_13 = parseIso$twoDigitNumber(s, i + 4 | 0);
      } else {
        tmp_13 = 0;
      }
      var offsetMinute = tmp_13;
      var tmp_14;
      if (offsetStrLength > 6) {
        tmp_14 = parseIso$twoDigitNumber(s, i + 7 | 0);
      } else {
        tmp_14 = 0;
      }
      var offsetSecond = tmp_14;
      if (offsetMinute > 59) {
        return parseIso$parseFailure(isoString, 'Expected offset-minute-of-hour in 0..59, got ' + offsetMinute);
      }
      if (offsetSecond > 59) {
        return parseIso$parseFailure(isoString, 'Expected offset-second-of-minute in 0..59, got ' + offsetSecond);
      }
      if (offsetHour > 17 && !(offsetHour === 18 && offsetMinute === 0 && offsetSecond === 0)) {
        // Inline function 'kotlin.text.substring' call
        var startIndex_1 = i;
        var endIndex_1 = charSequenceLength(s);
        var tmp$ret$15 = toString_1(charSequenceSubSequence(s, startIndex_1, endIndex_1));
        return parseIso$parseFailure(isoString, 'Expected an offset in -18:00..+18:00, got ' + tmp$ret$15);
      }
      tmp_11 = imul((imul(offsetHour, 3600) + imul(offsetMinute, 60) | 0) + offsetSecond | 0, sign === Char$__init__impl__fq95zl(45) ? -1 : 1);
    } else {
      return parseIso$parseFailure(isoString, 'Expected the UTC offset at position ' + i + ", got '" + toString(sign) + "'");
    }
    var offsetSeconds = tmp_11;
    if (!(1 <= month ? month <= 12 : false)) {
      return parseIso$parseFailure(isoString, 'Expected a month number in 1..12, got ' + month);
    }
    if (!(1 <= day ? day <= monthLength(month, isLeapYear(year)) : false)) {
      return parseIso$parseFailure(isoString, 'Expected a valid day-of-month for month ' + month + ' of year ' + year + ', got ' + day);
    }
    if (hour > 23) {
      return parseIso$parseFailure(isoString, 'Expected hour in 0..23, got ' + hour);
    }
    if (minute > 59) {
      return parseIso$parseFailure(isoString, 'Expected minute-of-hour in 0..59, got ' + minute);
    }
    if (second > 59) {
      return parseIso$parseFailure(isoString, 'Expected second-of-minute in 0..59, got ' + second);
    }
    // Inline function 'kotlin.time.UnboundLocalDateTime.toInstant' call
    var this_0 = new UnboundLocalDateTime(year, month, day, hour, minute, second, nanosecond);
    // Inline function 'kotlin.run' call
    // Inline function 'kotlin.run' call
    var y = fromInt(this_0.yc_1);
    var total = multiply(numberToLong(365), y);
    if (compare(y, new Long(0, 0)) >= 0) {
      var tmp_15 = total;
      // Inline function 'kotlin.Long.plus' call
      // Inline function 'kotlin.Long.div' call
      var this_1 = add(y, fromInt(3));
      var tmp_16 = divide(this_1, fromInt(4));
      // Inline function 'kotlin.Long.plus' call
      // Inline function 'kotlin.Long.div' call
      var this_2 = add(y, fromInt(99));
      var tmp$ret$24 = divide(this_2, fromInt(100));
      var tmp_17 = subtract(tmp_16, tmp$ret$24);
      // Inline function 'kotlin.Long.plus' call
      // Inline function 'kotlin.Long.div' call
      var this_3 = add(y, fromInt(399));
      var tmp$ret$26 = divide(this_3, fromInt(400));
      total = add(tmp_15, add(tmp_17, tmp$ret$26));
    } else {
      var tmp_18 = total;
      // Inline function 'kotlin.Long.div' call
      var tmp_19 = divide(y, fromInt(-4));
      // Inline function 'kotlin.Long.div' call
      var tmp$ret$28 = divide(y, fromInt(-100));
      var tmp_20 = subtract(tmp_19, tmp$ret$28);
      // Inline function 'kotlin.Long.div' call
      var tmp$ret$29 = divide(y, fromInt(-400));
      total = subtract(tmp_18, add(tmp_20, tmp$ret$29));
    }
    var tmp0 = total;
    // Inline function 'kotlin.Long.plus' call
    var other = (imul(367, this_0.zc_1) - 362 | 0) / 12 | 0;
    total = add(tmp0, fromInt(other));
    var tmp0_0 = total;
    // Inline function 'kotlin.Long.plus' call
    var other_0 = this_0.ad_1 - 1 | 0;
    total = add(tmp0_0, fromInt(other_0));
    if (this_0.zc_1 > 2) {
      var _unary__edvuaz = total;
      total = subtract(_unary__edvuaz, get_ONE());
      if (!isLeapYear(this_0.yc_1)) {
        var _unary__edvuaz_0 = total;
        total = subtract(_unary__edvuaz_0, get_ONE());
      }
    }
    // Inline function 'kotlin.Long.minus' call
    var this_4 = total;
    var epochDays = subtract(this_4, fromInt(719528));
    var daySeconds = (imul(this_0.bd_1, 3600) + imul(this_0.cd_1, 60) | 0) + this_0.dd_1 | 0;
    // Inline function 'kotlin.Long.times' call
    // Inline function 'kotlin.Long.plus' call
    var this_5 = multiply(epochDays, fromInt(86400));
    // Inline function 'kotlin.Long.minus' call
    var this_6 = add(this_5, fromInt(daySeconds));
    var epochSeconds = subtract(this_6, fromInt(offsetSeconds));
    var p1 = this_0.ed_1;
    return new InstantParseResult$Success(epochSeconds, p1);
  }
  var UnboundLocalDateTime$Companion$instance;
  function UnboundLocalDateTime$Companion() {
  }
  protoOf(UnboundLocalDateTime$Companion).xc = function (instant) {
    var localSecond = instant.uc_1;
    // Inline function 'kotlin.floorDiv' call
    var other = new Long(86400, 0);
    var q = divide(localSecond, other);
    if (compare(bitwiseXor(localSecond, other), new Long(0, 0)) < 0 && !equalsLong(multiply(q, other), localSecond)) {
      var _unary__edvuaz = q;
      q = subtract(_unary__edvuaz, get_ONE());
    }
    var epochDays = q;
    // Inline function 'kotlin.mod' call
    var other_0 = new Long(86400, 0);
    var r = modulo(localSecond, other_0);
    var tmp$ret$1 = add(r, bitwiseAnd(other_0, shiftRight(bitwiseAnd(bitwiseXor(r, other_0), bitwiseOr(r, negate(r))), 63)));
    var secsOfDay = convertToInt(tmp$ret$1);
    var year;
    var month;
    var day;
    // Inline function 'kotlin.run' call
    // Inline function 'kotlin.Long.plus' call
    var zeroDay = add(epochDays, fromInt(719528));
    // Inline function 'kotlin.Long.minus' call
    var this_0 = zeroDay;
    zeroDay = subtract(this_0, fromInt(60));
    var adjust = new Long(0, 0);
    if (compare(zeroDay, new Long(0, 0)) < 0) {
      // Inline function 'kotlin.Long.plus' call
      var this_1 = zeroDay;
      // Inline function 'kotlin.Long.div' call
      var this_2 = add(this_1, fromInt(1));
      // Inline function 'kotlin.Long.minus' call
      var this_3 = divide(this_2, fromInt(146097));
      var adjustCycles = subtract(this_3, fromInt(1));
      // Inline function 'kotlin.Long.times' call
      adjust = multiply(adjustCycles, fromInt(400));
      var tmp = zeroDay;
      // Inline function 'kotlin.Long.times' call
      var this_4 = negate(adjustCycles);
      var tmp$ret$10 = multiply(this_4, fromInt(146097));
      zeroDay = add(tmp, tmp$ret$10);
    }
    // Inline function 'kotlin.Long.plus' call
    var this_5 = multiply(numberToLong(400), zeroDay);
    // Inline function 'kotlin.Long.div' call
    var this_6 = add(this_5, fromInt(591));
    var yearEst = divide(this_6, fromInt(146097));
    var tmp_0 = zeroDay;
    var tmp_1 = multiply(numberToLong(365), yearEst);
    // Inline function 'kotlin.Long.div' call
    var this_7 = yearEst;
    var tmp$ret$13 = divide(this_7, fromInt(4));
    var tmp_2 = add(tmp_1, tmp$ret$13);
    // Inline function 'kotlin.Long.div' call
    var this_8 = yearEst;
    var tmp$ret$14 = divide(this_8, fromInt(100));
    var tmp_3 = subtract(tmp_2, tmp$ret$14);
    // Inline function 'kotlin.Long.div' call
    var this_9 = yearEst;
    var tmp$ret$15 = divide(this_9, fromInt(400));
    var doyEst = subtract(tmp_0, add(tmp_3, tmp$ret$15));
    if (compare(doyEst, new Long(0, 0)) < 0) {
      var _unary__edvuaz_0 = yearEst;
      yearEst = subtract(_unary__edvuaz_0, get_ONE());
      var tmp_4 = zeroDay;
      var tmp_5 = multiply(numberToLong(365), yearEst);
      // Inline function 'kotlin.Long.div' call
      var this_10 = yearEst;
      var tmp$ret$16 = divide(this_10, fromInt(4));
      var tmp_6 = add(tmp_5, tmp$ret$16);
      // Inline function 'kotlin.Long.div' call
      var this_11 = yearEst;
      var tmp$ret$17 = divide(this_11, fromInt(100));
      var tmp_7 = subtract(tmp_6, tmp$ret$17);
      // Inline function 'kotlin.Long.div' call
      var this_12 = yearEst;
      var tmp$ret$18 = divide(this_12, fromInt(400));
      doyEst = subtract(tmp_4, add(tmp_7, tmp$ret$18));
    }
    yearEst = add(yearEst, adjust);
    var marchDoy0 = convertToInt(doyEst);
    var marchMonth0 = (imul(marchDoy0, 5) + 2 | 0) / 153 | 0;
    month = ((marchMonth0 + 2 | 0) % 12 | 0) + 1 | 0;
    day = (marchDoy0 - ((imul(marchMonth0, 306) + 5 | 0) / 10 | 0) | 0) + 1 | 0;
    var tmp0 = yearEst;
    // Inline function 'kotlin.Long.plus' call
    var other_1 = marchMonth0 / 10 | 0;
    var tmp$ret$19 = add(tmp0, fromInt(other_1));
    year = convertToInt(tmp$ret$19);
    var hours = secsOfDay / 3600 | 0;
    var secondWithoutHours = secsOfDay - imul(hours, 3600) | 0;
    var minutes = secondWithoutHours / 60 | 0;
    var second = secondWithoutHours - imul(minutes, 60) | 0;
    return new UnboundLocalDateTime(year, month, day, hours, minutes, second, instant.vc_1);
  };
  function UnboundLocalDateTime(year, month, day, hour, minute, second, nanosecond) {
    this.yc_1 = year;
    this.zc_1 = month;
    this.ad_1 = day;
    this.bd_1 = hour;
    this.cd_1 = minute;
    this.dd_1 = second;
    this.ed_1 = nanosecond;
  }
  protoOf(UnboundLocalDateTime).toString = function () {
    return 'UnboundLocalDateTime(' + this.yc_1 + '-' + this.zc_1 + '-' + this.ad_1 + ' ' + this.bd_1 + ':' + this.cd_1 + ':' + this.dd_1 + '.' + this.ed_1 + ')';
  };
  function InstantFormatException(message) {
    IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, this);
    captureStack(this, InstantFormatException);
  }
  function truncateForErrorMessage(_this__u8e3s4, maxLength) {
    _init_properties_Instant_kt__2myitt();
    var tmp;
    if (charSequenceLength(_this__u8e3s4) <= maxLength) {
      tmp = toString_1(_this__u8e3s4);
    } else {
      // Inline function 'kotlin.text.substring' call
      tmp = toString_1(charSequenceSubSequence(_this__u8e3s4, 0, maxLength)) + '...';
    }
    return tmp;
  }
  function monthLength(_this__u8e3s4, isLeapYear) {
    _init_properties_Instant_kt__2myitt();
    switch (_this__u8e3s4) {
      case 2:
        return isLeapYear ? 29 : 28;
      case 4:
      case 6:
      case 9:
      case 11:
        return 30;
      default:
        return 31;
    }
  }
  function isLeapYear(year) {
    _init_properties_Instant_kt__2myitt();
    return (year & 3) === 0 && (!((year % 100 | 0) === 0) || (year % 400 | 0) === 0);
  }
  function formatIso$appendTwoDigits(_this__u8e3s4, $this_buildString, number) {
    if (number < 10) {
      _this__u8e3s4.s(Char$__init__impl__fq95zl(48));
    }
    $this_buildString.p9(number);
  }
  function parseIso$parseFailure($isoString, error) {
    return new InstantParseResult$Failure(error + ' when parsing an Instant from "' + truncateForErrorMessage($isoString, 64) + '"', $isoString);
  }
  function parseIso$expect($isoString, what, where, predicate) {
    var c = charSequenceGet($isoString, where);
    var tmp;
    if (predicate(new Char(c))) {
      tmp = null;
    } else {
      tmp = parseIso$parseFailure($isoString, 'Expected ' + what + ", but got '" + toString(c) + "' at position " + where);
    }
    return tmp;
  }
  function parseIso$lambda(it) {
    _init_properties_Instant_kt__2myitt();
    return equals(it, new Char(Char$__init__impl__fq95zl(45)));
  }
  function parseIso$lambda_0(it) {
    _init_properties_Instant_kt__2myitt();
    return equals(it, new Char(Char$__init__impl__fq95zl(45)));
  }
  function parseIso$lambda_1(it) {
    _init_properties_Instant_kt__2myitt();
    return equals(it, new Char(Char$__init__impl__fq95zl(84))) || equals(it, new Char(Char$__init__impl__fq95zl(116)));
  }
  function parseIso$lambda_2(it) {
    _init_properties_Instant_kt__2myitt();
    return equals(it, new Char(Char$__init__impl__fq95zl(58)));
  }
  function parseIso$lambda_3(it) {
    _init_properties_Instant_kt__2myitt();
    return equals(it, new Char(Char$__init__impl__fq95zl(58)));
  }
  function parseIso$lambda_4(it) {
    _init_properties_Instant_kt__2myitt();
    var containsArg = it.l1_1;
    return Char$__init__impl__fq95zl(48) <= containsArg ? containsArg <= Char$__init__impl__fq95zl(57) : false;
  }
  function parseIso$twoDigitNumber(s, index) {
    return imul(Char$minus_impl_uffpsb(charSequenceGet(s, index), Char$__init__impl__fq95zl(48)), 10) + Char$minus_impl_uffpsb(charSequenceGet(s, index + 1 | 0), Char$__init__impl__fq95zl(48)) | 0;
  }
  var properties_initialized_Instant_kt_xip69;
  function _init_properties_Instant_kt__2myitt() {
    var state = properties_initialized_Instant_kt_xip69;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_Instant_kt_xip69 = 0;
    try {
      // Inline function 'kotlin.intArrayOf' call
      POWERS_OF_TEN = new Int32Array([1, 10, 100, 1000, 10000, 100000, 1000000, 10000000, 100000000, 1000000000]);
      // Inline function 'kotlin.intArrayOf' call
      asciiDigitPositionsInIsoStringAfterYear = new Int32Array([1, 2, 4, 5, 7, 8, 10, 11, 13, 14]);
      // Inline function 'kotlin.intArrayOf' call
      colonsInIsoOffsetString = new Int32Array([3, 6]);
      // Inline function 'kotlin.intArrayOf' call
      asciiDigitsInIsoOffsetString = new Int32Array([1, 2, 4, 5, 7, 8]);
    } catch ($p) {
      var reason = $p;
      properties_initialized_Instant_kt_xip69 = 2;
      staticInitializationFailure(reason);
    }
  }
  function get_UNDEFINED_RESULT() {
    _init_properties_DeepRecursive_kt__zbwcac();
    return UNDEFINED_RESULT;
  }
  var UNDEFINED_RESULT;
  function DeepRecursiveScope() {
  }
  function invoke(_this__u8e3s4, value) {
    _init_properties_DeepRecursive_kt__zbwcac();
    return (new DeepRecursiveScopeImpl(_this__u8e3s4.kd_1, value)).pd();
  }
  function DeepRecursiveFunction(block) {
    this.kd_1 = block;
  }
  function DeepRecursiveScopeImpl(block, value) {
    DeepRecursiveScope.call(this);
    this.ld_1 = isSuspendFunction(block, 2) ? block : THROW_CCE();
    this.md_1 = value;
    this.nd_1 = isInterface(this, Continuation) ? this : THROW_CCE();
    this.od_1 = get_UNDEFINED_RESULT();
  }
  protoOf(DeepRecursiveScopeImpl).s7 = function () {
    return EmptyCoroutineContext$getInstance();
  };
  protoOf(DeepRecursiveScopeImpl).qd = function (result) {
    this.nd_1 = null;
    this.od_1 = result;
  };
  protoOf(DeepRecursiveScopeImpl).x7 = function (result) {
    return this.qd(result);
  };
  protoOf(DeepRecursiveScopeImpl).jd = function (value, $completion) {
    this.nd_1 = isInterface($completion, Continuation) ? $completion : THROW_CCE();
    this.md_1 = value;
    return get_COROUTINE_SUSPENDED();
  };
  protoOf(DeepRecursiveScopeImpl).pd = function () {
    $l$loop: while (true) {
      var result = this.od_1;
      var tmp0_elvis_lhs = this.nd_1;
      var tmp;
      if (tmp0_elvis_lhs == null) {
        // Inline function 'kotlin.getOrThrow' call
        var this_0 = new Result(result) instanceof Result ? result : THROW_CCE();
        throwOnFailure(this_0);
        return Result$__get_value__impl__988e58(this_0);
      } else {
        tmp = tmp0_elvis_lhs;
      }
      var cont = tmp;
      if (equals(get_UNDEFINED_RESULT(), result)) {
        var tmp_0;
        try {
          var tmp0 = this.ld_1;
          // Inline function 'kotlin.coroutines.intrinsics.startCoroutineUninterceptedOrReturn' call
          var param = this.md_1;
          tmp_0 = startCoroutineUninterceptedOrReturnNonGeneratorVersion(tmp0, this, param, cont);
        } catch ($p) {
          if ($p instanceof Error) {
            var e = $p;
            // Inline function 'kotlin.coroutines.resumeWithException' call
            // Inline function 'kotlin.Result$Companion.failure' call
            var tmp$ret$3 = Result$__init__impl__6qmjmw(createFailure(e));
            cont.x7(tmp$ret$3);
            continue $l$loop;
          } else {
            throw $p;
          }
        }
        var r = tmp_0;
        if (!(r === get_COROUTINE_SUSPENDED())) {
          // Inline function 'kotlin.coroutines.resume' call
          // Inline function 'kotlin.Result$Companion.success' call
          var tmp$ret$5 = Result$__init__impl__6qmjmw(r);
          cont.x7(tmp$ret$5);
        }
      } else {
        this.od_1 = get_UNDEFINED_RESULT();
        cont.x7(result);
      }
    }
  };
  var properties_initialized_DeepRecursive_kt_5z0al2;
  function _init_properties_DeepRecursive_kt__zbwcac() {
    var state = properties_initialized_DeepRecursive_kt_5z0al2;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_DeepRecursive_kt_5z0al2 = 0;
    try {
      // Inline function 'kotlin.Result$Companion.success' call
      var value = get_COROUTINE_SUSPENDED();
      UNDEFINED_RESULT = Result$__init__impl__6qmjmw(value);
    } catch ($p) {
      var reason = $p;
      properties_initialized_DeepRecursive_kt_5z0al2 = 2;
      staticInitializationFailure(reason);
    }
  }
  var LazyThreadSafetyMode$static_init_state;
  function LazyThreadSafetyMode$static_init() {
    var state = LazyThreadSafetyMode$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(LazyThreadSafetyMode);
    }
    LazyThreadSafetyMode$static_init_state = 0;
    try {
      LazyThreadSafetyMode$SYNCHRONIZED$instance = new LazyThreadSafetyMode('SYNCHRONIZED', 0);
      LazyThreadSafetyMode$PUBLICATION$instance = new LazyThreadSafetyMode('PUBLICATION', 1);
      LazyThreadSafetyMode$NONE$instance = new LazyThreadSafetyMode('NONE', 2);
    } catch ($p) {
      var reason = $p;
      LazyThreadSafetyMode$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  var LazyThreadSafetyMode$SYNCHRONIZED$instance;
  var LazyThreadSafetyMode$PUBLICATION$instance;
  var LazyThreadSafetyMode$NONE$instance;
  function LazyThreadSafetyMode$PUBLICATION$getInstance() {
    LazyThreadSafetyMode$static_init();
    return LazyThreadSafetyMode$PUBLICATION$instance;
  }
  function LazyThreadSafetyMode(name, ordinal) {
    Enum.call(this, name, ordinal);
  }
  function UnsafeLazyImpl(initializer) {
    this.rd_1 = initializer;
    this.sd_1 = UNINITIALIZED_VALUE$instance;
  }
  protoOf(UnsafeLazyImpl).a2 = function () {
    if (this.sd_1 === UNINITIALIZED_VALUE$instance) {
      this.sd_1 = ensureNotNull(this.rd_1)();
      this.rd_1 = null;
    }
    return this.sd_1;
  };
  protoOf(UnsafeLazyImpl).td = function () {
    return !(this.sd_1 === UNINITIALIZED_VALUE$instance);
  };
  protoOf(UnsafeLazyImpl).toString = function () {
    return this.td() ? toString_0(this.a2()) : 'Lazy value not initialized yet.';
  };
  var UNINITIALIZED_VALUE$instance;
  function UNINITIALIZED_VALUE() {
  }
  var Result$Companion$instance;
  function Result$__init__impl__6qmjmw(value) {
    return value;
  }
  function Result$__get_value__impl__988e58($this) {
    return $this;
  }
  function Result$__get_isFailure__impl__57ml9p($this) {
    return Result$__get_value__impl__988e58($this) instanceof Result$Failure;
  }
  function Result$exceptionOrNull_impl_zaq091($this) {
    var tmp;
    if (Result$__get_value__impl__988e58($this) instanceof Result$Failure) {
      tmp = Result$__get_value__impl__988e58($this).ud_1;
    } else {
      tmp = null;
    }
    return tmp;
  }
  function Result$toString_impl_tkvsqu($this) {
    var tmp;
    if (Result$__get_value__impl__988e58($this) instanceof Result$Failure) {
      tmp = Result$__get_value__impl__988e58($this).toString();
    } else {
      tmp = 'Success(' + toString_0(Result$__get_value__impl__988e58($this)) + ')';
    }
    return tmp;
  }
  function Result$Companion() {
  }
  function Result$Failure(exception) {
    this.ud_1 = exception;
  }
  protoOf(Result$Failure).equals = function (other) {
    var tmp;
    if (other instanceof Result$Failure) {
      tmp = equals(this.ud_1, other.ud_1);
    } else {
      tmp = false;
    }
    return tmp;
  };
  protoOf(Result$Failure).hashCode = function () {
    return hashCode_0(this.ud_1);
  };
  protoOf(Result$Failure).toString = function () {
    return 'Failure(' + this.ud_1.toString() + ')';
  };
  function Result$hashCode_impl_jp2cff($this) {
    return $this == null ? 0 : hashCode_0($this);
  }
  function Result$equals_impl_twazd3($this, other) {
    if (!(other instanceof Result))
      return false;
    var tmp0_other_with_cast = other.vd_1;
    if (!equals($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function Result(value) {
    this.vd_1 = value;
  }
  protoOf(Result).toString = function () {
    return Result$toString_impl_tkvsqu(this.vd_1);
  };
  protoOf(Result).hashCode = function () {
    return Result$hashCode_impl_jp2cff(this.vd_1);
  };
  protoOf(Result).equals = function (other) {
    return Result$equals_impl_twazd3(this.vd_1, other);
  };
  function throwOnFailure(_this__u8e3s4) {
    if (Result$__get_value__impl__988e58(_this__u8e3s4) instanceof Result$Failure)
      throw Result$__get_value__impl__988e58(_this__u8e3s4).ud_1;
  }
  function createFailure(exception) {
    return new Result$Failure(exception);
  }
  function NotImplementedError(message) {
    message = message === VOID ? 'An operation is not implemented.' : message;
    Error$Error_init_$Init$_0(message, this);
    captureStack(this, NotImplementedError);
  }
  function Pair(first, second) {
    this.va_1 = first;
    this.wa_1 = second;
  }
  protoOf(Pair).toString = function () {
    return '(' + toString_0(this.va_1) + ', ' + toString_0(this.wa_1) + ')';
  };
  protoOf(Pair).xa = function () {
    return this.va_1;
  };
  protoOf(Pair).ya = function () {
    return this.wa_1;
  };
  protoOf(Pair).hashCode = function () {
    var result = this.va_1 == null ? 0 : hashCode_0(this.va_1);
    result = imul(result, 31) + (this.wa_1 == null ? 0 : hashCode_0(this.wa_1)) | 0;
    return result;
  };
  protoOf(Pair).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof Pair))
      return false;
    if (!equals(this.va_1, other.va_1))
      return false;
    if (!equals(this.wa_1, other.wa_1))
      return false;
    return true;
  };
  function to(_this__u8e3s4, that) {
    return new Pair(_this__u8e3s4, that);
  }
  function Triple(first, second, third) {
    this.wd_1 = first;
    this.xd_1 = second;
    this.yd_1 = third;
  }
  protoOf(Triple).toString = function () {
    return '(' + toString_0(this.wd_1) + ', ' + toString_0(this.xd_1) + ', ' + toString_0(this.yd_1) + ')';
  };
  protoOf(Triple).hashCode = function () {
    var result = this.wd_1 == null ? 0 : hashCode_0(this.wd_1);
    result = imul(result, 31) + (this.xd_1 == null ? 0 : hashCode_0(this.xd_1)) | 0;
    result = imul(result, 31) + (this.yd_1 == null ? 0 : hashCode_0(this.yd_1)) | 0;
    return result;
  };
  protoOf(Triple).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof Triple))
      return false;
    if (!equals(this.wd_1, other.wd_1))
      return false;
    if (!equals(this.xd_1, other.xd_1))
      return false;
    if (!equals(this.yd_1, other.yd_1))
      return false;
    return true;
  };
  var Uuid$Companion$instance;
  function Uuid$Companion$getInstance() {
    Uuid$static_init();
    return Uuid$Companion$instance;
  }
  var Uuid$static_init_state;
  function Uuid$static_init() {
    var state = Uuid$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(Uuid);
    }
    Uuid$static_init_state = 0;
    try {
      if (Uuid$Companion$instance == null)
        new Uuid$Companion();
    } catch ($p) {
      var reason = $p;
      Uuid$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function Uuid$Companion() {
    Uuid$Companion$instance = this;
    this.ba_1 = new Uuid(new Long(0, 0), new Long(0, 0));
    this.ca_1 = 16;
    this.da_1 = 128;
  }
  protoOf(Uuid$Companion).ea = function (mostSignificantBits, leastSignificantBits) {
    var tmp;
    if (equalsLong(mostSignificantBits, new Long(0, 0)) && equalsLong(leastSignificantBits, new Long(0, 0))) {
      tmp = this.ba_1;
    } else {
      tmp = new Uuid(mostSignificantBits, leastSignificantBits);
    }
    return tmp;
  };
  protoOf(Uuid$Companion).zd = function (uuidString) {
    switch (uuidString.length) {
      case 36:
        var tmp = uuidParseHexDash(uuidString);
        break;
      case 32:
        tmp = uuidParseHex(uuidString);
        break;
      default:
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Expected either a 36-char string in the standard hex-and-dash UUID format or a 32-char hexadecimal string, ' + ('but was "' + truncateForErrorMessage_0(uuidString, 64) + '" of length ' + uuidString.length));
    }
    return tmp;
  };
  function Uuid(mostSignificantBits, leastSignificantBits) {
    Uuid$Companion$getInstance();
    Uuid$static_init();
    this.ae_1 = mostSignificantBits;
    this.be_1 = leastSignificantBits;
  }
  protoOf(Uuid).toString = function () {
    return this.ce();
  };
  protoOf(Uuid).ce = function () {
    var bytes = new Int8Array(36);
    formatBytesInto(this.ae_1, bytes, 0, 0, 4);
    // Inline function 'kotlin.code' call
    var this_0 = Char$__init__impl__fq95zl(45);
    var tmp$ret$0 = Char$toInt_impl_972ymf(this_0);
    bytes[8] = toByte(tmp$ret$0);
    formatBytesInto(this.ae_1, bytes, 9, 4, 6);
    // Inline function 'kotlin.code' call
    var this_1 = Char$__init__impl__fq95zl(45);
    var tmp$ret$1 = Char$toInt_impl_972ymf(this_1);
    bytes[13] = toByte(tmp$ret$1);
    formatBytesInto(this.ae_1, bytes, 14, 6, 8);
    // Inline function 'kotlin.code' call
    var this_2 = Char$__init__impl__fq95zl(45);
    var tmp$ret$2 = Char$toInt_impl_972ymf(this_2);
    bytes[18] = toByte(tmp$ret$2);
    formatBytesInto(this.be_1, bytes, 19, 0, 2);
    // Inline function 'kotlin.code' call
    var this_3 = Char$__init__impl__fq95zl(45);
    var tmp$ret$3 = Char$toInt_impl_972ymf(this_3);
    bytes[23] = toByte(tmp$ret$3);
    formatBytesInto(this.be_1, bytes, 24, 2, 8);
    return decodeToString(bytes);
  };
  protoOf(Uuid).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof Uuid))
      return false;
    return equalsLong(this.ae_1, other.ae_1) && equalsLong(this.be_1, other.be_1);
  };
  protoOf(Uuid).de = function (other) {
    var tmp;
    if (!equalsLong(this.ae_1, other.ae_1)) {
      // Inline function 'kotlin.toULong' call
      var this_0 = this.ae_1;
      var tmp0 = ULong$__init__impl__fjierw(this_0);
      // Inline function 'kotlin.toULong' call
      var this_1 = other.ae_1;
      // Inline function 'kotlin.ULong.compareTo' call
      var other_0 = ULong$__init__impl__fjierw(this_1);
      tmp = ulongCompare(ULong$__get_data__impl__cmi1vp(tmp0), ULong$__get_data__impl__cmi1vp(other_0));
    } else {
      // Inline function 'kotlin.toULong' call
      var this_2 = this.be_1;
      var tmp0_0 = ULong$__init__impl__fjierw(this_2);
      // Inline function 'kotlin.toULong' call
      var this_3 = other.be_1;
      // Inline function 'kotlin.ULong.compareTo' call
      var other_1 = ULong$__init__impl__fjierw(this_3);
      tmp = ulongCompare(ULong$__get_data__impl__cmi1vp(tmp0_0), ULong$__get_data__impl__cmi1vp(other_1));
    }
    return tmp;
  };
  protoOf(Uuid).d = function (other) {
    var tmp = ensureNotNull(other);
    return this.de(tmp instanceof Uuid ? tmp : THROW_CCE());
  };
  protoOf(Uuid).hashCode = function () {
    return bitwiseXor(this.ae_1, this.be_1).hashCode();
  };
  function truncateForErrorMessage_0(_this__u8e3s4, maxLength) {
    return _this__u8e3s4.length <= maxLength ? _this__u8e3s4 : substring_0(_this__u8e3s4, 0, maxLength) + '...';
  }
  function uuidThrowUnexpectedCharacterException(inputString, errorDescription, errorIndex) {
    throw IllegalArgumentException$IllegalArgumentException_init_$Create$_0('Expected ' + errorDescription + ' at index ' + errorIndex + ", but was '" + toString(charCodeAt(inputString, errorIndex)) + "'");
  }
  var UByte$Companion$instance;
  function UByte$Companion$getInstance() {
    UByte$static_init();
    return UByte$Companion$instance;
  }
  var UByte$static_init_state;
  function UByte$static_init() {
    var state = UByte$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(UByte);
    }
    UByte$static_init_state = 0;
    try {
      if (UByte$Companion$instance == null)
        new UByte$Companion();
    } catch ($p) {
      var reason = $p;
      UByte$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function UByte$__init__impl__jlrdug(data) {
    UByte$static_init();
    return data;
  }
  function UByte$__get_data__impl__8eji49($this) {
    return $this;
  }
  function UByte$Companion() {
    UByte$Companion$instance = this;
    this.ee_1 = UByte$__init__impl__jlrdug(0);
    this.fe_1 = UByte$__init__impl__jlrdug(-1);
    this.ge_1 = 1;
    this.he_1 = 8;
  }
  function UByte$compareTo_impl_8bbppo($this, other) {
    // Inline function 'kotlin.UByte.toInt' call
    var tmp = UByte$__get_data__impl__8eji49($this) & 255;
    // Inline function 'kotlin.UByte.toInt' call
    var tmp$ret$1 = UByte$__get_data__impl__8eji49(other) & 255;
    return compareTo(tmp, tmp$ret$1);
  }
  function UByte$compareTo_impl_8bbppo_0($this, other) {
    var tmp = ensureNotNull(other);
    return UByte$compareTo_impl_8bbppo($this.ie_1, tmp instanceof UByte ? tmp.ie_1 : THROW_CCE());
  }
  function UByte$toString_impl_38hv9i($this) {
    // Inline function 'kotlin.UByte.toInt' call
    return (UByte$__get_data__impl__8eji49($this) & 255).toString();
  }
  function UByte$hashCode_impl_ozns2d($this) {
    return $this;
  }
  function UByte$equals_impl_jdipq1($this, other) {
    if (!(other instanceof UByte))
      return false;
    if (!($this === other.ie_1))
      return false;
    return true;
  }
  function UByte(data) {
    UByte$Companion$getInstance();
    this.ie_1 = data;
  }
  protoOf(UByte).je = function (other) {
    return UByte$compareTo_impl_8bbppo(this.ie_1, other);
  };
  protoOf(UByte).d = function (other) {
    return UByte$compareTo_impl_8bbppo_0(this, other);
  };
  protoOf(UByte).toString = function () {
    return UByte$toString_impl_38hv9i(this.ie_1);
  };
  protoOf(UByte).hashCode = function () {
    return UByte$hashCode_impl_ozns2d(this.ie_1);
  };
  protoOf(UByte).equals = function (other) {
    return UByte$equals_impl_jdipq1(this.ie_1, other);
  };
  function UByteArray$__init__impl__r6hmvd(storage) {
    return storage;
  }
  function UByteArray$__get_storage__impl__n13fgz($this) {
    return $this;
  }
  function UByteArray$__init__impl__r6hmvd_0(size) {
    return UByteArray$__init__impl__r6hmvd(new Int8Array(size));
  }
  function UByteArray$get_impl_5kd94x($this, index) {
    // Inline function 'kotlin.toUByte' call
    var this_0 = UByteArray$__get_storage__impl__n13fgz($this)[index];
    return UByte$__init__impl__jlrdug(this_0);
  }
  function UByteArray$set_impl_eufua5($this, index, value) {
    // Inline function 'kotlin.UByte.toByte' call
    UByteArray$__get_storage__impl__n13fgz($this)[index] = UByte$__get_data__impl__8eji49(value);
  }
  function UByteArray$__get_size__impl__g71o8f($this) {
    return UByteArray$__get_storage__impl__n13fgz($this).length;
  }
  function UByteArray$iterator_impl_ogb8rt($this) {
    return new UByteArray$Iterator(UByteArray$__get_storage__impl__n13fgz($this));
  }
  function UByteArray$Iterator(array) {
    this.ke_1 = array;
    this.le_1 = 0;
  }
  protoOf(UByteArray$Iterator).u = function () {
    return this.le_1 < this.ke_1.length;
  };
  protoOf(UByteArray$Iterator).me = function () {
    var tmp;
    if (this.le_1 < this.ke_1.length) {
      var _unary__edvuaz = this.le_1;
      this.le_1 = _unary__edvuaz + 1 | 0;
      // Inline function 'kotlin.toUByte' call
      var this_0 = this.ke_1[_unary__edvuaz];
      tmp = UByte$__init__impl__jlrdug(this_0);
    } else {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0(this.le_1.toString());
    }
    return tmp;
  };
  protoOf(UByteArray$Iterator).v = function () {
    return new UByte(this.me());
  };
  function UByteArray$isEmpty_impl_har7oy($this) {
    return UByteArray$__get_storage__impl__n13fgz($this).length === 0;
  }
  function UByteArray$toString_impl_l0d5zt($this) {
    return 'UByteArray(' + 'storage=' + toString_1($this) + ')';
  }
  function UByteArray$hashCode_impl_qsqt2($this) {
    return hashCode_0($this);
  }
  function UByteArray$equals_impl_jgcr3a($this, other) {
    if (!(other instanceof UByteArray))
      return false;
    var tmp0_other_with_cast = other.ne_1;
    if (!equals($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function UByteArray(storage) {
    this.ne_1 = storage;
  }
  protoOf(UByteArray).z = function () {
    return UByteArray$__get_size__impl__g71o8f(this.ne_1);
  };
  protoOf(UByteArray).t = function () {
    return UByteArray$iterator_impl_ogb8rt(this.ne_1);
  };
  protoOf(UByteArray).r = function () {
    return UByteArray$isEmpty_impl_har7oy(this.ne_1);
  };
  protoOf(UByteArray).toString = function () {
    return UByteArray$toString_impl_l0d5zt(this.ne_1);
  };
  protoOf(UByteArray).hashCode = function () {
    return UByteArray$hashCode_impl_qsqt2(this.ne_1);
  };
  protoOf(UByteArray).equals = function (other) {
    return UByteArray$equals_impl_jgcr3a(this.ne_1, other);
  };
  var UInt$Companion$instance;
  function UInt$Companion$getInstance() {
    UInt$static_init();
    return UInt$Companion$instance;
  }
  var UInt$static_init_state;
  function UInt$static_init() {
    var state = UInt$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(UInt);
    }
    UInt$static_init_state = 0;
    try {
      if (UInt$Companion$instance == null)
        new UInt$Companion();
    } catch ($p) {
      var reason = $p;
      UInt$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function UInt$__init__impl__unqkj9(data) {
    UInt$static_init();
    return data;
  }
  function UInt$__get_data__impl__yvdep0($this) {
    return $this;
  }
  function UInt$Companion() {
    UInt$Companion$instance = this;
    this.oe_1 = UInt$__init__impl__unqkj9(0);
    this.pe_1 = UInt$__init__impl__unqkj9(-1);
    this.qe_1 = 4;
    this.re_1 = 32;
  }
  function UInt$compareTo_impl_krl889($this, other) {
    return uintCompare(UInt$__get_data__impl__yvdep0($this), UInt$__get_data__impl__yvdep0(other));
  }
  function UInt$compareTo_impl_krl889_0($this, other) {
    var tmp = ensureNotNull(other);
    return UInt$compareTo_impl_krl889($this.se_1, tmp instanceof UInt ? tmp.se_1 : THROW_CCE());
  }
  function UInt$toString_impl_7thbfb($this) {
    // Inline function 'kotlin.uintToString' call
    // Inline function 'kotlin.uintToDouble' call
    return (UInt$__get_data__impl__yvdep0($this) >>> 0).toString();
  }
  function UInt$hashCode_impl_dxoldk($this) {
    return $this;
  }
  function UInt$equals_impl_y5a6zg($this, other) {
    if (!(other instanceof UInt))
      return false;
    if (!($this === other.se_1))
      return false;
    return true;
  }
  function UInt(data) {
    UInt$Companion$getInstance();
    this.se_1 = data;
  }
  protoOf(UInt).te = function (other) {
    return UInt$compareTo_impl_krl889(this.se_1, other);
  };
  protoOf(UInt).d = function (other) {
    return UInt$compareTo_impl_krl889_0(this, other);
  };
  protoOf(UInt).toString = function () {
    return UInt$toString_impl_7thbfb(this.se_1);
  };
  protoOf(UInt).hashCode = function () {
    return UInt$hashCode_impl_dxoldk(this.se_1);
  };
  protoOf(UInt).equals = function (other) {
    return UInt$equals_impl_y5a6zg(this.se_1, other);
  };
  function UIntArray$__init__impl__z8af7q(storage) {
    return storage;
  }
  function UIntArray$__get_storage__impl__setvsg($this) {
    return $this;
  }
  function UIntArray$__init__impl__z8af7q_0(size) {
    return UIntArray$__init__impl__z8af7q(new Int32Array(size));
  }
  function UIntArray$get_impl_5hlxjw($this, index) {
    // Inline function 'kotlin.toUInt' call
    var this_0 = UIntArray$__get_storage__impl__setvsg($this)[index];
    return UInt$__init__impl__unqkj9(this_0);
  }
  function UIntArray$set_impl_3sgnlc($this, index, value) {
    // Inline function 'kotlin.UInt.toInt' call
    UIntArray$__get_storage__impl__setvsg($this)[index] = UInt$__get_data__impl__yvdep0(value);
  }
  function UIntArray$__get_size__impl__b1m232($this) {
    return UIntArray$__get_storage__impl__setvsg($this).length;
  }
  function UIntArray$iterator_impl_wi4146($this) {
    return new UIntArray$Iterator(UIntArray$__get_storage__impl__setvsg($this));
  }
  function UIntArray$Iterator(array) {
    this.ue_1 = array;
    this.ve_1 = 0;
  }
  protoOf(UIntArray$Iterator).u = function () {
    return this.ve_1 < this.ue_1.length;
  };
  protoOf(UIntArray$Iterator).we = function () {
    var tmp;
    if (this.ve_1 < this.ue_1.length) {
      var _unary__edvuaz = this.ve_1;
      this.ve_1 = _unary__edvuaz + 1 | 0;
      // Inline function 'kotlin.toUInt' call
      var this_0 = this.ue_1[_unary__edvuaz];
      tmp = UInt$__init__impl__unqkj9(this_0);
    } else {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0(this.ve_1.toString());
    }
    return tmp;
  };
  protoOf(UIntArray$Iterator).v = function () {
    return new UInt(this.we());
  };
  function UIntArray$isEmpty_impl_agfxgx($this) {
    return UIntArray$__get_storage__impl__setvsg($this).length === 0;
  }
  function UIntArray$toString_impl_cykdng($this) {
    return 'UIntArray(' + 'storage=' + toString_1($this) + ')';
  }
  function UIntArray$hashCode_impl_8slj5f($this) {
    return hashCode_0($this);
  }
  function UIntArray$equals_impl_dipb4n($this, other) {
    if (!(other instanceof UIntArray))
      return false;
    var tmp0_other_with_cast = other.xe_1;
    if (!equals($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function UIntArray(storage) {
    this.xe_1 = storage;
  }
  protoOf(UIntArray).z = function () {
    return UIntArray$__get_size__impl__b1m232(this.xe_1);
  };
  protoOf(UIntArray).t = function () {
    return UIntArray$iterator_impl_wi4146(this.xe_1);
  };
  protoOf(UIntArray).r = function () {
    return UIntArray$isEmpty_impl_agfxgx(this.xe_1);
  };
  protoOf(UIntArray).toString = function () {
    return UIntArray$toString_impl_cykdng(this.xe_1);
  };
  protoOf(UIntArray).hashCode = function () {
    return UIntArray$hashCode_impl_8slj5f(this.xe_1);
  };
  protoOf(UIntArray).equals = function (other) {
    return UIntArray$equals_impl_dipb4n(this.xe_1, other);
  };
  var ULong$Companion$instance;
  function ULong$Companion$getInstance() {
    ULong$static_init();
    return ULong$Companion$instance;
  }
  var ULong$static_init_state;
  function ULong$static_init() {
    var state = ULong$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ULong);
    }
    ULong$static_init_state = 0;
    try {
      if (ULong$Companion$instance == null)
        new ULong$Companion();
    } catch ($p) {
      var reason = $p;
      ULong$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ULong$__init__impl__fjierw(data) {
    ULong$static_init();
    return data;
  }
  function ULong$__get_data__impl__cmi1vp($this) {
    return $this;
  }
  function ULong$Companion() {
    ULong$Companion$instance = this;
    this.ye_1 = ULong$__init__impl__fjierw(new Long(0, 0));
    this.ze_1 = ULong$__init__impl__fjierw(new Long(-1, -1));
    this.af_1 = 8;
    this.bf_1 = 64;
  }
  function ULong$compareTo_impl_7t671c($this, other) {
    return ulongCompare(ULong$__get_data__impl__cmi1vp($this), ULong$__get_data__impl__cmi1vp(other));
  }
  function ULong$compareTo_impl_7t671c_0($this, other) {
    var tmp = ensureNotNull(other);
    return ULong$compareTo_impl_7t671c($this.cf_1, tmp instanceof ULong ? tmp.cf_1 : THROW_CCE());
  }
  function ULong$toString_impl_7aquc2($this) {
    // Inline function 'kotlin.ulongToString' call
    var value = ULong$__get_data__impl__cmi1vp($this);
    return ulongToString(value, 10);
  }
  function ULong$hashCode_impl_t1wr4x($this) {
    return $this.hashCode();
  }
  function ULong$equals_impl_sjme6d($this, other) {
    if (!(other instanceof ULong))
      return false;
    var tmp0_other_with_cast = other.cf_1;
    if (!equalsLong($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function ULong(data) {
    ULong$Companion$getInstance();
    this.cf_1 = data;
  }
  protoOf(ULong).df = function (other) {
    return ULong$compareTo_impl_7t671c(this.cf_1, other);
  };
  protoOf(ULong).d = function (other) {
    return ULong$compareTo_impl_7t671c_0(this, other);
  };
  protoOf(ULong).toString = function () {
    return ULong$toString_impl_7aquc2(this.cf_1);
  };
  protoOf(ULong).hashCode = function () {
    return ULong$hashCode_impl_t1wr4x(this.cf_1);
  };
  protoOf(ULong).equals = function (other) {
    return ULong$equals_impl_sjme6d(this.cf_1, other);
  };
  function ULongArray$__init__impl__fz0jjx(storage) {
    return storage;
  }
  function ULongArray$__get_storage__impl__wn23jt($this) {
    return $this;
  }
  function ULongArray$__init__impl__fz0jjx_0(size) {
    return ULongArray$__init__impl__fz0jjx(longArray(size));
  }
  function ULongArray$get_impl_9mm87h($this, index) {
    // Inline function 'kotlin.toULong' call
    var this_0 = ULongArray$__get_storage__impl__wn23jt($this)[index];
    return ULong$__init__impl__fjierw(this_0);
  }
  function ULongArray$set_impl_iwotcp($this, index, value) {
    // Inline function 'kotlin.ULong.toLong' call
    ULongArray$__get_storage__impl__wn23jt($this)[index] = ULong$__get_data__impl__cmi1vp(value);
  }
  function ULongArray$__get_size__impl__iuihob($this) {
    return ULongArray$__get_storage__impl__wn23jt($this).length;
  }
  function ULongArray$iterator_impl_d8u5gd($this) {
    return new ULongArray$Iterator(ULongArray$__get_storage__impl__wn23jt($this));
  }
  function ULongArray$Iterator(array) {
    this.ef_1 = array;
    this.ff_1 = 0;
  }
  protoOf(ULongArray$Iterator).u = function () {
    return this.ff_1 < this.ef_1.length;
  };
  protoOf(ULongArray$Iterator).gf = function () {
    var tmp;
    if (this.ff_1 < this.ef_1.length) {
      var _unary__edvuaz = this.ff_1;
      this.ff_1 = _unary__edvuaz + 1 | 0;
      // Inline function 'kotlin.toULong' call
      var this_0 = this.ef_1[_unary__edvuaz];
      tmp = ULong$__init__impl__fjierw(this_0);
    } else {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0(this.ff_1.toString());
    }
    return tmp;
  };
  protoOf(ULongArray$Iterator).v = function () {
    return new ULong(this.gf());
  };
  function ULongArray$isEmpty_impl_d2snxi($this) {
    return ULongArray$__get_storage__impl__wn23jt($this).length === 0;
  }
  function ULongArray$toString_impl_w7u9b9($this) {
    return 'ULongArray(' + 'storage=' + toString_1($this) + ')';
  }
  function ULongArray$hashCode_impl_agocie($this) {
    return hashCode_0($this);
  }
  function ULongArray$equals_impl_urw182($this, other) {
    if (!(other instanceof ULongArray))
      return false;
    var tmp0_other_with_cast = other.hf_1;
    if (!equals($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function ULongArray(storage) {
    this.hf_1 = storage;
  }
  protoOf(ULongArray).z = function () {
    return ULongArray$__get_size__impl__iuihob(this.hf_1);
  };
  protoOf(ULongArray).t = function () {
    return ULongArray$iterator_impl_d8u5gd(this.hf_1);
  };
  protoOf(ULongArray).r = function () {
    return ULongArray$isEmpty_impl_d2snxi(this.hf_1);
  };
  protoOf(ULongArray).toString = function () {
    return ULongArray$toString_impl_w7u9b9(this.hf_1);
  };
  protoOf(ULongArray).hashCode = function () {
    return ULongArray$hashCode_impl_agocie(this.hf_1);
  };
  protoOf(ULongArray).equals = function (other) {
    return ULongArray$equals_impl_urw182(this.hf_1, other);
  };
  var UShort$Companion$instance;
  function UShort$Companion$getInstance() {
    UShort$static_init();
    return UShort$Companion$instance;
  }
  var UShort$static_init_state;
  function UShort$static_init() {
    var state = UShort$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(UShort);
    }
    UShort$static_init_state = 0;
    try {
      if (UShort$Companion$instance == null)
        new UShort$Companion();
    } catch ($p) {
      var reason = $p;
      UShort$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function UShort$__init__impl__7pn4oy(data) {
    UShort$static_init();
    return data;
  }
  function UShort$__get_data__impl__lsr6bz($this) {
    return $this;
  }
  function UShort$Companion() {
    UShort$Companion$instance = this;
    this.if_1 = UShort$__init__impl__7pn4oy(0);
    this.jf_1 = UShort$__init__impl__7pn4oy(-1);
    this.kf_1 = 2;
    this.lf_1 = 16;
  }
  function UShort$compareTo_impl_ltfbkm($this, other) {
    // Inline function 'kotlin.UShort.toInt' call
    var tmp = UShort$__get_data__impl__lsr6bz($this) & 65535;
    // Inline function 'kotlin.UShort.toInt' call
    var tmp$ret$1 = UShort$__get_data__impl__lsr6bz(other) & 65535;
    return compareTo(tmp, tmp$ret$1);
  }
  function UShort$compareTo_impl_ltfbkm_0($this, other) {
    var tmp = ensureNotNull(other);
    return UShort$compareTo_impl_ltfbkm($this.mf_1, tmp instanceof UShort ? tmp.mf_1 : THROW_CCE());
  }
  function UShort$toString_impl_f4m4f0($this) {
    // Inline function 'kotlin.UShort.toInt' call
    return (UShort$__get_data__impl__lsr6bz($this) & 65535).toString();
  }
  function UShort$hashCode_impl_y5c0r9($this) {
    return $this;
  }
  function UShort$equals_impl_w3myrz($this, other) {
    if (!(other instanceof UShort))
      return false;
    if (!($this === other.mf_1))
      return false;
    return true;
  }
  function UShort(data) {
    UShort$Companion$getInstance();
    this.mf_1 = data;
  }
  protoOf(UShort).nf = function (other) {
    return UShort$compareTo_impl_ltfbkm(this.mf_1, other);
  };
  protoOf(UShort).d = function (other) {
    return UShort$compareTo_impl_ltfbkm_0(this, other);
  };
  protoOf(UShort).toString = function () {
    return UShort$toString_impl_f4m4f0(this.mf_1);
  };
  protoOf(UShort).hashCode = function () {
    return UShort$hashCode_impl_y5c0r9(this.mf_1);
  };
  protoOf(UShort).equals = function (other) {
    return UShort$equals_impl_w3myrz(this.mf_1, other);
  };
  function UShortArray$__init__impl__g8f5o3(storage) {
    return storage;
  }
  function UShortArray$__get_storage__impl__odbr99($this) {
    return $this;
  }
  function UShortArray$__init__impl__g8f5o3_0(size) {
    return UShortArray$__init__impl__g8f5o3(new Int16Array(size));
  }
  function UShortArray$get_impl_hghiaf($this, index) {
    // Inline function 'kotlin.toUShort' call
    var this_0 = UShortArray$__get_storage__impl__odbr99($this)[index];
    return UShort$__init__impl__7pn4oy(this_0);
  }
  function UShortArray$set_impl_qqk3fn($this, index, value) {
    // Inline function 'kotlin.UShort.toShort' call
    UShortArray$__get_storage__impl__odbr99($this)[index] = UShort$__get_data__impl__lsr6bz(value);
  }
  function UShortArray$__get_size__impl__gijssl($this) {
    return UShortArray$__get_storage__impl__odbr99($this).length;
  }
  function UShortArray$iterator_impl_di8rkj($this) {
    return new UShortArray$Iterator(UShortArray$__get_storage__impl__odbr99($this));
  }
  function UShortArray$Iterator(array) {
    this.of_1 = array;
    this.pf_1 = 0;
  }
  protoOf(UShortArray$Iterator).u = function () {
    return this.pf_1 < this.of_1.length;
  };
  protoOf(UShortArray$Iterator).qf = function () {
    var tmp;
    if (this.pf_1 < this.of_1.length) {
      var _unary__edvuaz = this.pf_1;
      this.pf_1 = _unary__edvuaz + 1 | 0;
      // Inline function 'kotlin.toUShort' call
      var this_0 = this.of_1[_unary__edvuaz];
      tmp = UShort$__init__impl__7pn4oy(this_0);
    } else {
      throw NoSuchElementException$NoSuchElementException_init_$Create$_0(this.pf_1.toString());
    }
    return tmp;
  };
  protoOf(UShortArray$Iterator).v = function () {
    return new UShort(this.qf());
  };
  function UShortArray$isEmpty_impl_3wjjh8($this) {
    return UShortArray$__get_storage__impl__odbr99($this).length === 0;
  }
  function UShortArray$toString_impl_vyfn73($this) {
    return 'UShortArray(' + 'storage=' + toString_1($this) + ')';
  }
  function UShortArray$hashCode_impl_a79qe8($this) {
    return hashCode_0($this);
  }
  function UShortArray$equals_impl_t3fsg4($this, other) {
    if (!(other instanceof UShortArray))
      return false;
    var tmp0_other_with_cast = other.rf_1;
    if (!equals($this, tmp0_other_with_cast))
      return false;
    return true;
  }
  function UShortArray(storage) {
    this.rf_1 = storage;
  }
  protoOf(UShortArray).z = function () {
    return UShortArray$__get_size__impl__gijssl(this.rf_1);
  };
  protoOf(UShortArray).t = function () {
    return UShortArray$iterator_impl_di8rkj(this.rf_1);
  };
  protoOf(UShortArray).r = function () {
    return UShortArray$isEmpty_impl_3wjjh8(this.rf_1);
  };
  protoOf(UShortArray).toString = function () {
    return UShortArray$toString_impl_vyfn73(this.rf_1);
  };
  protoOf(UShortArray).hashCode = function () {
    return UShortArray$hashCode_impl_a79qe8(this.rf_1);
  };
  protoOf(UShortArray).equals = function (other) {
    return UShortArray$equals_impl_t3fsg4(this.rf_1, other);
  };
  function toUInt(_this__u8e3s4) {
    var tmp0_elvis_lhs = toUIntOrNull(_this__u8e3s4);
    var tmp;
    var tmp_0 = tmp0_elvis_lhs;
    if ((tmp_0 == null ? null : new UInt(tmp_0)) == null) {
      numberFormatError(_this__u8e3s4);
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function toULong(_this__u8e3s4) {
    var tmp0_elvis_lhs = toULongOrNull(_this__u8e3s4);
    var tmp;
    var tmp_0 = tmp0_elvis_lhs;
    if ((tmp_0 == null ? null : new ULong(tmp_0)) == null) {
      numberFormatError(_this__u8e3s4);
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function toUByte(_this__u8e3s4) {
    var tmp0_elvis_lhs = toUByteOrNull(_this__u8e3s4);
    var tmp;
    var tmp_0 = tmp0_elvis_lhs;
    if ((tmp_0 == null ? null : new UByte(tmp_0)) == null) {
      numberFormatError(_this__u8e3s4);
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function toUShort(_this__u8e3s4) {
    var tmp0_elvis_lhs = toUShortOrNull(_this__u8e3s4);
    var tmp;
    var tmp_0 = tmp0_elvis_lhs;
    if ((tmp_0 == null ? null : new UShort(tmp_0)) == null) {
      numberFormatError(_this__u8e3s4);
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function toULongOrNull(_this__u8e3s4) {
    return toULongOrNull_0(_this__u8e3s4, 10);
  }
  function toUIntOrNull(_this__u8e3s4) {
    return toUIntOrNull_0(_this__u8e3s4, 10);
  }
  function toUByteOrNull(_this__u8e3s4) {
    return toUByteOrNull_0(_this__u8e3s4, 10);
  }
  function toUShortOrNull(_this__u8e3s4) {
    return toUShortOrNull_0(_this__u8e3s4, 10);
  }
  function toULongOrNull_0(_this__u8e3s4, radix) {
    checkRadix(radix);
    var length = _this__u8e3s4.length;
    if (length === 0)
      return null;
    var limit = ULong$__init__impl__fjierw(new Long(-1, -1));
    var start;
    var firstChar = charCodeAt(_this__u8e3s4, 0);
    if (Char$compareTo_impl_dm7mnv(firstChar, Char$__init__impl__fq95zl(48)) < 0) {
      if (length === 1 || !(firstChar === Char$__init__impl__fq95zl(43)))
        return null;
      start = 1;
    } else {
      start = 0;
    }
    var limitForMaxRadix = ULong$__init__impl__fjierw(new Long(477218588, 119304647));
    var limitBeforeMul = limitForMaxRadix;
    // Inline function 'kotlin.toULong' call
    var uradix = ULong$__init__impl__fjierw(fromInt(radix));
    var result = ULong$__init__impl__fjierw(new Long(0, 0));
    var inductionVariable = start;
    if (inductionVariable < length)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var digit = digitOf(charCodeAt(_this__u8e3s4, i), radix);
        if (digit < 0)
          return null;
        var tmp0 = result;
        // Inline function 'kotlin.ULong.compareTo' call
        var other = limitBeforeMul;
        if (ulongCompare(ULong$__get_data__impl__cmi1vp(tmp0), ULong$__get_data__impl__cmi1vp(other)) > 0) {
          if (equals(limitBeforeMul, limitForMaxRadix)) {
            // Inline function 'kotlin.ULong.div' call
            limitBeforeMul = ulongDivide(limit, uradix);
            var tmp0_0 = result;
            // Inline function 'kotlin.ULong.compareTo' call
            var other_0 = limitBeforeMul;
            if (ulongCompare(ULong$__get_data__impl__cmi1vp(tmp0_0), ULong$__get_data__impl__cmi1vp(other_0)) > 0) {
              return null;
            }
          } else {
            return null;
          }
        }
        // Inline function 'kotlin.ULong.times' call
        var this_0 = result;
        result = ULong$__init__impl__fjierw(multiply(ULong$__get_data__impl__cmi1vp(this_0), ULong$__get_data__impl__cmi1vp(uradix)));
        var beforeAdding = result;
        var tmp0_1 = result;
        // Inline function 'kotlin.toUInt' call
        // Inline function 'kotlin.ULong.plus' call
        // Inline function 'kotlin.UInt.toULong' call
        var this_1 = UInt$__init__impl__unqkj9(digit);
        // Inline function 'kotlin.uintToULong' call
        // Inline function 'kotlin.uintToLong' call
        var value = UInt$__get_data__impl__yvdep0(this_1);
        var tmp$ret$9 = bitwiseAnd(fromInt(value), new Long(-1, 0));
        // Inline function 'kotlin.ULong.plus' call
        var other_1 = ULong$__init__impl__fjierw(tmp$ret$9);
        result = ULong$__init__impl__fjierw(add(ULong$__get_data__impl__cmi1vp(tmp0_1), ULong$__get_data__impl__cmi1vp(other_1)));
        // Inline function 'kotlin.ULong.compareTo' call
        var this_2 = result;
        if (ulongCompare(ULong$__get_data__impl__cmi1vp(this_2), ULong$__get_data__impl__cmi1vp(beforeAdding)) < 0)
          return null;
      }
       while (inductionVariable < length);
    return result;
  }
  function toUIntOrNull_0(_this__u8e3s4, radix) {
    checkRadix(radix);
    var length = _this__u8e3s4.length;
    if (length === 0)
      return null;
    var limit = UInt$__init__impl__unqkj9(-1);
    var start;
    var firstChar = charCodeAt(_this__u8e3s4, 0);
    if (Char$compareTo_impl_dm7mnv(firstChar, Char$__init__impl__fq95zl(48)) < 0) {
      if (length === 1 || !(firstChar === Char$__init__impl__fq95zl(43)))
        return null;
      start = 1;
    } else {
      start = 0;
    }
    var limitForMaxRadix = UInt$__init__impl__unqkj9(119304647);
    var limitBeforeMul = limitForMaxRadix;
    // Inline function 'kotlin.toUInt' call
    var uradix = UInt$__init__impl__unqkj9(radix);
    var result = UInt$__init__impl__unqkj9(0);
    var inductionVariable = start;
    if (inductionVariable < length)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var digit = digitOf(charCodeAt(_this__u8e3s4, i), radix);
        if (digit < 0)
          return null;
        var tmp0 = result;
        // Inline function 'kotlin.UInt.compareTo' call
        var other = limitBeforeMul;
        if (uintCompare(UInt$__get_data__impl__yvdep0(tmp0), UInt$__get_data__impl__yvdep0(other)) > 0) {
          if (limitBeforeMul === limitForMaxRadix) {
            // Inline function 'kotlin.UInt.div' call
            limitBeforeMul = uintDivide(limit, uradix);
            var tmp0_0 = result;
            // Inline function 'kotlin.UInt.compareTo' call
            var other_0 = limitBeforeMul;
            if (uintCompare(UInt$__get_data__impl__yvdep0(tmp0_0), UInt$__get_data__impl__yvdep0(other_0)) > 0) {
              return null;
            }
          } else {
            return null;
          }
        }
        // Inline function 'kotlin.UInt.times' call
        var this_0 = result;
        result = UInt$__init__impl__unqkj9(imul(UInt$__get_data__impl__yvdep0(this_0), UInt$__get_data__impl__yvdep0(uradix)));
        var beforeAdding = result;
        var tmp0_1 = result;
        // Inline function 'kotlin.toUInt' call
        // Inline function 'kotlin.UInt.plus' call
        var other_1 = UInt$__init__impl__unqkj9(digit);
        result = UInt$__init__impl__unqkj9(UInt$__get_data__impl__yvdep0(tmp0_1) + UInt$__get_data__impl__yvdep0(other_1) | 0);
        // Inline function 'kotlin.UInt.compareTo' call
        var this_1 = result;
        if (uintCompare(UInt$__get_data__impl__yvdep0(this_1), UInt$__get_data__impl__yvdep0(beforeAdding)) < 0)
          return null;
      }
       while (inductionVariable < length);
    return result;
  }
  function toUByteOrNull_0(_this__u8e3s4, radix) {
    var tmp0_elvis_lhs = toUIntOrNull_0(_this__u8e3s4, radix);
    var tmp;
    var tmp_0 = tmp0_elvis_lhs;
    if ((tmp_0 == null ? null : new UInt(tmp_0)) == null) {
      return null;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var int = tmp;
    // Inline function 'kotlin.UInt.compareTo' call
    // Inline function 'kotlin.UByte.toUInt' call
    var this_0 = UByte$__init__impl__jlrdug(-1);
    // Inline function 'kotlin.UInt.compareTo' call
    var other = UInt$__init__impl__unqkj9(UByte$__get_data__impl__8eji49(this_0) & 255);
    if (uintCompare(UInt$__get_data__impl__yvdep0(int), UInt$__get_data__impl__yvdep0(other)) > 0)
      return null;
    // Inline function 'kotlin.UInt.toUByte' call
    // Inline function 'kotlin.toUByte' call
    var this_1 = UInt$__get_data__impl__yvdep0(int);
    return UByte$__init__impl__jlrdug(toByte(this_1));
  }
  function toUShortOrNull_0(_this__u8e3s4, radix) {
    var tmp0_elvis_lhs = toUIntOrNull_0(_this__u8e3s4, radix);
    var tmp;
    var tmp_0 = tmp0_elvis_lhs;
    if ((tmp_0 == null ? null : new UInt(tmp_0)) == null) {
      return null;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var int = tmp;
    // Inline function 'kotlin.UInt.compareTo' call
    // Inline function 'kotlin.UShort.toUInt' call
    var this_0 = UShort$__init__impl__7pn4oy(-1);
    // Inline function 'kotlin.UInt.compareTo' call
    var other = UInt$__init__impl__unqkj9(UShort$__get_data__impl__lsr6bz(this_0) & 65535);
    if (uintCompare(UInt$__get_data__impl__yvdep0(int), UInt$__get_data__impl__yvdep0(other)) > 0)
      return null;
    // Inline function 'kotlin.UInt.toUShort' call
    // Inline function 'kotlin.toUShort' call
    var this_1 = UInt$__get_data__impl__yvdep0(int);
    return UShort$__init__impl__7pn4oy(toShort(this_1));
  }
  //region block: post-declaration
  protoOf(InternalHashMap).j5 = containsAllEntries;
  //endregion
  //region block: init
  Char$static_init_state = 1;
  Enum$Companion$instance = new Enum$Companion();
  Long$static_init_state = 1;
  properties_initialized_bitUtils_kt_i2bo3e = 1;
  ByteCompanionObject$instance = new ByteCompanionObject();
  ShortCompanionObject$instance = new ShortCompanionObject();
  IntCompanionObject$instance = new IntCompanionObject();
  FloatCompanionObject$instance = new FloatCompanionObject();
  DoubleCompanionObject$instance = new DoubleCompanionObject();
  StringCompanionObject$instance = new StringCompanionObject();
  BooleanCompanionObject$instance = new BooleanCompanionObject();
  properties_initialized_reflectRuntime_kt_inkhwd = 1;
  Unit$instance = new Unit();
  ArrayList$static_init_state = 1;
  _stableSortingIsSupported = null;
  InternalHashMap$Companion$instance = new InternalHashMap$Companion();
  CompletedContinuation$instance = new CompletedContinuation();
  properties_initialized_primitives_kt_jle18u = 1;
  properties_initialized_stringJs_kt_nta8o4 = 1;
  properties_initialized_utf8Encoding_kt_eee1vq = 1;
  DurationUnit$static_init_state = 1;
  AbstractList$Companion$instance = new AbstractList$Companion();
  AbstractMap$Companion$instance = new AbstractMap$Companion();
  AbstractSet$Companion$instance = new AbstractSet$Companion();
  EmptyIterator$instance = new EmptyIterator();
  ContinuationInterceptor$Key$instance = new ContinuationInterceptor$Key();
  CoroutineSingletons$static_init_state = 1;
  EnumEntriesList$static_init_state = 1;
  IntRange$static_init_state = 1;
  IntProgression$Companion$instance = new IntProgression$Companion();
  properties_initialized_HexExtensions_kt_h16sbl = 1;
  LinesIterator$State$instance = new LinesIterator$State();
  Duration$static_init_state = 1;
  LongParser$static_init_state = 1;
  FractionalParser$instance = new FractionalParser();
  Instant$static_init_state = 1;
  UnboundLocalDateTime$Companion$instance = new UnboundLocalDateTime$Companion();
  properties_initialized_Instant_kt_xip69 = 1;
  properties_initialized_DeepRecursive_kt_5z0al2 = 1;
  LazyThreadSafetyMode$static_init_state = 1;
  UNINITIALIZED_VALUE$instance = new UNINITIALIZED_VALUE();
  Result$Companion$instance = new Result$Companion();
  Uuid$static_init_state = 1;
  UByte$static_init_state = 1;
  UInt$static_init_state = 1;
  ULong$static_init_state = 1;
  UShort$static_init_state = 1;
  //endregion
  //region block: eager init
  ONE = fromInt(1);
  MAX_VALUE = new Long(-1, 2147483647);
  MIN_VALUE = new Long(0, -2147483648);
  ToStringTable = makeToStringTable();
  VOID = void 0;
  //endregion
  //region block: exports
  _.$_$ = _.$_$ || {};
  _.$_$.a = findAssociatedObject;
  _.$_$.b = VOID;
  _.$_$.c = Duration$toIsoString_impl_5nxjoi;
  _.$_$.d = Char$__init__impl__fq95zl;
  _.$_$.e = Char$minus_impl_uffpsb;
  _.$_$.f = Char$toInt_impl_972ymf;
  _.$_$.g = toString;
  _.$_$.h = Result$__init__impl__6qmjmw;
  _.$_$.i = Result$__get_isFailure__impl__57ml9p;
  _.$_$.j = Result$__get_value__impl__988e58;
  _.$_$.k = UByte$__init__impl__jlrdug;
  _.$_$.l = UByte$__get_data__impl__8eji49;
  _.$_$.m = UByte$toString_impl_38hv9i;
  _.$_$.n = UByteArray$__init__impl__r6hmvd;
  _.$_$.o = UByteArray$__init__impl__r6hmvd_0;
  _.$_$.p = UByteArray$get_impl_5kd94x;
  _.$_$.q = UByteArray$set_impl_eufua5;
  _.$_$.r = UByteArray$__get_size__impl__g71o8f;
  _.$_$.s = UByteArray$__get_storage__impl__n13fgz;
  _.$_$.t = UInt$__init__impl__unqkj9;
  _.$_$.u = UInt$__get_data__impl__yvdep0;
  _.$_$.v = UInt$toString_impl_7thbfb;
  _.$_$.w = UIntArray$__init__impl__z8af7q_0;
  _.$_$.x = UIntArray$__init__impl__z8af7q;
  _.$_$.y = UIntArray$get_impl_5hlxjw;
  _.$_$.z = UIntArray$set_impl_3sgnlc;
  _.$_$.a1 = UIntArray$__get_size__impl__b1m232;
  _.$_$.b1 = UIntArray$__get_storage__impl__setvsg;
  _.$_$.c1 = ULong$__init__impl__fjierw;
  _.$_$.d1 = ULong$__get_data__impl__cmi1vp;
  _.$_$.e1 = ULong$toString_impl_7aquc2;
  _.$_$.f1 = ULongArray$__init__impl__fz0jjx_0;
  _.$_$.g1 = ULongArray$__init__impl__fz0jjx;
  _.$_$.h1 = ULongArray$get_impl_9mm87h;
  _.$_$.i1 = ULongArray$set_impl_iwotcp;
  _.$_$.j1 = ULongArray$__get_size__impl__iuihob;
  _.$_$.k1 = ULongArray$__get_storage__impl__wn23jt;
  _.$_$.l1 = UShort$__init__impl__7pn4oy;
  _.$_$.m1 = UShort$__get_data__impl__lsr6bz;
  _.$_$.n1 = UShort$toString_impl_f4m4f0;
  _.$_$.o1 = UShortArray$__init__impl__g8f5o3_0;
  _.$_$.p1 = UShortArray$__init__impl__g8f5o3;
  _.$_$.q1 = UShortArray$get_impl_hghiaf;
  _.$_$.r1 = UShortArray$set_impl_qqk3fn;
  _.$_$.s1 = UShortArray$__get_size__impl__gijssl;
  _.$_$.t1 = UShortArray$__get_storage__impl__odbr99;
  _.$_$.u1 = LazyThreadSafetyMode$PUBLICATION$getInstance;
  _.$_$.v1 = BooleanCompanionObject$instance;
  _.$_$.w1 = ByteCompanionObject$instance;
  _.$_$.x1 = DoubleCompanionObject$instance;
  _.$_$.y1 = FloatCompanionObject$instance;
  _.$_$.z1 = IntCompanionObject$instance;
  _.$_$.a2 = ShortCompanionObject$instance;
  _.$_$.b2 = StringCompanionObject$instance;
  _.$_$.c2 = PrimitiveClasses$getInstance;
  _.$_$.d2 = Duration$Companion$getInstance;
  _.$_$.e2 = Instant$Companion$getInstance;
  _.$_$.f2 = Uuid$Companion$getInstance;
  _.$_$.g2 = Char$Companion$getInstance;
  _.$_$.h2 = Long$Companion$getInstance;
  _.$_$.i2 = Result$Companion$instance;
  _.$_$.j2 = UByte$Companion$getInstance;
  _.$_$.k2 = UInt$Companion$getInstance;
  _.$_$.l2 = ULong$Companion$getInstance;
  _.$_$.m2 = UShort$Companion$getInstance;
  _.$_$.n2 = Unit$instance;
  _.$_$.o2 = ArrayList$ArrayList_init_$Create$_0;
  _.$_$.p2 = ArrayList$ArrayList_init_$Create$;
  _.$_$.q2 = ArrayList$ArrayList_init_$Create$_1;
  _.$_$.r2 = HashMap$HashMap_init_$Create$_0;
  _.$_$.s2 = HashMap$HashMap_init_$Create$;
  _.$_$.t2 = HashMap$HashMap_init_$Create$_1;
  _.$_$.u2 = HashSet$HashSet_init_$Create$_1;
  _.$_$.v2 = HashSet$HashSet_init_$Create$;
  _.$_$.w2 = HashSet$HashSet_init_$Create$_0;
  _.$_$.x2 = LinkedHashMap$LinkedHashMap_init_$Create$_0;
  _.$_$.y2 = LinkedHashMap$LinkedHashMap_init_$Create$;
  _.$_$.z2 = LinkedHashMap$LinkedHashMap_init_$Create$_1;
  _.$_$.a3 = LinkedHashSet$LinkedHashSet_init_$Create$_1;
  _.$_$.b3 = LinkedHashSet$LinkedHashSet_init_$Create$;
  _.$_$.c3 = LinkedHashSet$LinkedHashSet_init_$Create$_0;
  _.$_$.d3 = StringBuilder$StringBuilder_init_$Create$;
  _.$_$.e3 = StringBuilder$StringBuilder_init_$Create$_0;
  _.$_$.f3 = Exception$Exception_init_$Init$_1;
  _.$_$.g3 = IllegalArgumentException$IllegalArgumentException_init_$Init$;
  _.$_$.h3 = IllegalArgumentException$IllegalArgumentException_init_$Init$_0;
  _.$_$.i3 = IllegalArgumentException$IllegalArgumentException_init_$Create$_0;
  _.$_$.j3 = IllegalArgumentException$IllegalArgumentException_init_$Init$_1;
  _.$_$.k3 = IllegalStateException$IllegalStateException_init_$Create$_0;
  _.$_$.l3 = IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$_0;
  _.$_$.m3 = ArrayList;
  _.$_$.n3 = Collection;
  _.$_$.o3 = HashMap;
  _.$_$.p3 = HashSet;
  _.$_$.q3 = LinkedHashMap;
  _.$_$.r3 = LinkedHashSet;
  _.$_$.s3 = KtList;
  _.$_$.t3 = Map$Entry;
  _.$_$.u3 = KtMap;
  _.$_$.v3 = KtMutableList;
  _.$_$.w3 = KtMutableMap;
  _.$_$.x3 = KtMutableSet;
  _.$_$.y3 = KtSet;
  _.$_$.z3 = addAll;
  _.$_$.a4 = addAll_0;
  _.$_$.b4 = arrayCopy;
  _.$_$.c4 = checkCountOverflow;
  _.$_$.d4 = checkIndexOverflow;
  _.$_$.e4 = collectionSizeOrDefault;
  _.$_$.f4 = contentEquals;
  _.$_$.g4 = contentHashCode;
  _.$_$.h4 = contentToString;
  _.$_$.i4 = copyOf_5;
  _.$_$.j4 = copyOf_4;
  _.$_$.k4 = copyOf_7;
  _.$_$.l4 = copyOf_1;
  _.$_$.m4 = copyOf_6;
  _.$_$.n4 = copyOf_2;
  _.$_$.o4 = copyOf_3;
  _.$_$.p4 = copyOf_0;
  _.$_$.q4 = copyOf;
  _.$_$.r4 = copyToArray;
  _.$_$.s4 = distinct;
  _.$_$.t4 = eachCount;
  _.$_$.u4 = emptyList;
  _.$_$.v4 = emptyMap;
  _.$_$.w4 = getOrNull_0;
  _.$_$.x4 = getValue;
  _.$_$.y4 = indexOf;
  _.$_$.z4 = get_indices_0;
  _.$_$.a5 = get_indices;
  _.$_$.b5 = joinToString_0;
  _.$_$.c5 = get_lastIndex_0;
  _.$_$.d5 = get_lastIndex_2;
  _.$_$.e5 = lastOrNull;
  _.$_$.f5 = last;
  _.$_$.g5 = listOf;
  _.$_$.h5 = mapCapacity;
  _.$_$.i5 = mapOf_0;
  _.$_$.j5 = plus;
  _.$_$.k5 = removeLast;
  _.$_$.l5 = setOf_0;
  _.$_$.m5 = singleOrNull;
  _.$_$.n5 = sortedWith;
  _.$_$.o5 = toBooleanArray;
  _.$_$.p5 = toHashSet;
  _.$_$.q5 = toList_0;
  _.$_$.r5 = toList;
  _.$_$.s5 = toMap;
  _.$_$.t5 = toSet_0;
  _.$_$.u5 = toSet;
  _.$_$.v5 = withIndex;
  _.$_$.w5 = compareValues;
  _.$_$.x5 = get_COROUTINE_SUSPENDED;
  _.$_$.y5 = CoroutineImpl;
  _.$_$.z5 = enumEntries;
  _.$_$.a6 = staticInitializationFailure;
  _.$_$.b6 = throwNoWhenBranchMatchedException;
  _.$_$.c6 = add;
  _.$_$.d6 = bitwiseOr;
  _.$_$.e6 = compare;
  _.$_$.f6 = convertToByte;
  _.$_$.g6 = convertToInt;
  _.$_$.h6 = convertToShort;
  _.$_$.i6 = equalsLong;
  _.$_$.j6 = fromInt;
  _.$_$.k6 = invert;
  _.$_$.l6 = isLongArray;
  _.$_$.m6 = multiply;
  _.$_$.n6 = negate;
  _.$_$.o6 = numberToLong;
  _.$_$.p6 = shiftLeft;
  _.$_$.q6 = subtract;
  _.$_$.r6 = toNumber;
  _.$_$.s6 = FunctionAdapter;
  _.$_$.t6 = arrayIterator;
  _.$_$.u6 = booleanArray;
  _.$_$.v6 = captureStack;
  _.$_$.w6 = charArray;
  _.$_$.x6 = charCodeAt;
  _.$_$.y6 = charSequenceGet;
  _.$_$.z6 = charSequenceLength;
  _.$_$.a7 = charSequenceSubSequence;
  _.$_$.b7 = constructCallableReference;
  _.$_$.c7 = defineProp;
  _.$_$.d7 = equals;
  _.$_$.e7 = getBooleanHashCode;
  _.$_$.f7 = getPropertyCallableRef;
  _.$_$.g7 = getStringHashCode;
  _.$_$.h7 = hashCode_0;
  _.$_$.i7 = initMetadataForClass;
  _.$_$.j7 = initMetadataForCompanion;
  _.$_$.k7 = initMetadataForCoroutine;
  _.$_$.l7 = initMetadataForInterface;
  _.$_$.m7 = initMetadataForLambda;
  _.$_$.n7 = initMetadataForObject;
  _.$_$.o7 = isArray;
  _.$_$.p7 = isBooleanArray;
  _.$_$.q7 = isByteArray;
  _.$_$.r7 = isCharArray;
  _.$_$.s7 = isDoubleArray;
  _.$_$.t7 = isFloatArray;
  _.$_$.u7 = isIntArray;
  _.$_$.v7 = isInterface;
  _.$_$.w7 = isShortArray;
  _.$_$.x7 = get_js;
  _.$_$.y7 = longArray;
  _.$_$.z7 = numberRangeToNumber;
  _.$_$.a8 = numberToChar;
  _.$_$.b8 = objectCreate;
  _.$_$.c8 = protoOf;
  _.$_$.d8 = staticInitializationFailureWithClassName;
  _.$_$.e8 = toByte;
  _.$_$.f8 = toString_1;
  _.$_$.g8 = ClosedRange;
  _.$_$.h8 = coerceAtLeast;
  _.$_$.i8 = coerceAtMost;
  _.$_$.j8 = contains_0;
  _.$_$.k8 = step;
  _.$_$.l8 = until;
  _.$_$.m8 = createKType;
  _.$_$.n8 = getKClassFromExpression;
  _.$_$.o8 = getKClass;
  _.$_$.p8 = KClass;
  _.$_$.q8 = KProperty1;
  _.$_$.r8 = KTypeParameter;
  _.$_$.s8 = contains_1;
  _.$_$.t8 = equals_0;
  _.$_$.u8 = indexOf_1;
  _.$_$.v8 = indexOf_0;
  _.$_$.w8 = isBlank;
  _.$_$.x8 = lastIndexOf;
  _.$_$.y8 = removeSuffix;
  _.$_$.z8 = single_0;
  _.$_$.a9 = startsWith;
  _.$_$.b9 = substringAfter;
  _.$_$.c9 = substringBefore;
  _.$_$.d9 = substring_0;
  _.$_$.e9 = toBooleanStrictOrNull;
  _.$_$.f9 = toDoubleOrNull;
  _.$_$.g9 = toDouble;
  _.$_$.h9 = toIntOrNull;
  _.$_$.i9 = toInt;
  _.$_$.j9 = toLongOrNull;
  _.$_$.k9 = toUByte;
  _.$_$.l9 = toUInt;
  _.$_$.m9 = toULongOrNull;
  _.$_$.n9 = toULong;
  _.$_$.o9 = toUShort;
  _.$_$.p9 = trimIndent;
  _.$_$.q9 = Duration;
  _.$_$.r9 = Instant;
  _.$_$.s9 = Uuid;
  _.$_$.t9 = Char;
  _.$_$.u9 = Comparator;
  _.$_$.v9 = DeepRecursiveFunction;
  _.$_$.w9 = DeepRecursiveScope;
  _.$_$.x9 = Enum;
  _.$_$.y9 = Exception;
  _.$_$.z9 = IllegalArgumentException;
  _.$_$.aa = Long;
  _.$_$.ba = Pair;
  _.$_$.ca = Result;
  _.$_$.da = THROW_CCE;
  _.$_$.ea = Triple;
  _.$_$.fa = UByteArray;
  _.$_$.ga = UByte;
  _.$_$.ha = UIntArray;
  _.$_$.ia = UInt;
  _.$_$.ja = ULongArray;
  _.$_$.ka = ULong;
  _.$_$.la = UShortArray;
  _.$_$.ma = UShort;
  _.$_$.na = Unit;
  _.$_$.oa = arrayOf;
  _.$_$.pa = countTrailingZeroBits;
  _.$_$.qa = createFailure;
  _.$_$.ra = ensureNotNull;
  _.$_$.sa = invoke;
  _.$_$.ta = isFinite;
  _.$_$.ua = isFinite_0;
  _.$_$.va = lazy;
  _.$_$.wa = lazy_0;
  _.$_$.xa = noWhenBranchMatchedException;
  _.$_$.ya = plus_0;
  _.$_$.za = toString_0;
  _.$_$.ab = to;
  //endregion
  return _;
}));

//# sourceMappingURL=kotlin-kotlin-stdlib.js.map
