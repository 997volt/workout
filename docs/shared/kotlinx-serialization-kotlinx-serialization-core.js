(function (factory) {
  if (typeof define === 'function' && define.amd)
    define(['exports', './kotlin-kotlin-stdlib.js'], factory);
  else if (typeof exports === 'object')
    factory(module.exports, require('./kotlin-kotlin-stdlib.js'));
  else {
    if (typeof globalThis['kotlin-kotlin-stdlib'] === 'undefined') {
      throw new Error("Error loading module 'kotlinx-serialization-kotlinx-serialization-core'. Its dependency 'kotlin-kotlin-stdlib' was not found. Please, check whether 'kotlin-kotlin-stdlib' is loaded prior to 'kotlinx-serialization-kotlinx-serialization-core'.");
    }
    globalThis['kotlinx-serialization-kotlinx-serialization-core'] = factory(typeof globalThis['kotlinx-serialization-kotlinx-serialization-core'] === 'undefined' ? {} : globalThis['kotlinx-serialization-kotlinx-serialization-core'], globalThis['kotlin-kotlin-stdlib']);
  }
}(function (_, kotlin_kotlin) {
  'use strict';
  //region block: imports
  var imul = Math.imul;
  var protoOf = kotlin_kotlin.$_$.c8;
  var initMetadataForInterface = kotlin_kotlin.$_$.l7;
  var VOID = kotlin_kotlin.$_$.b;
  var StringCompanionObject$instance = kotlin_kotlin.$_$.b2;
  var Unit$instance = kotlin_kotlin.$_$.n2;
  var constructCallableReference = kotlin_kotlin.$_$.b7;
  var emptyList = kotlin_kotlin.$_$.u4;
  var LazyThreadSafetyMode$PUBLICATION$getInstance = kotlin_kotlin.$_$.u1;
  var lazy = kotlin_kotlin.$_$.va;
  var KProperty1 = kotlin_kotlin.$_$.q8;
  var getPropertyCallableRef = kotlin_kotlin.$_$.f7;
  var toString = kotlin_kotlin.$_$.f8;
  var initMetadataForClass = kotlin_kotlin.$_$.i7;
  var getKClassFromExpression = kotlin_kotlin.$_$.n8;
  var IllegalArgumentException$IllegalArgumentException_init_$Init$ = kotlin_kotlin.$_$.g3;
  var objectCreate = kotlin_kotlin.$_$.b8;
  var captureStack = kotlin_kotlin.$_$.v6;
  var IllegalArgumentException$IllegalArgumentException_init_$Init$_0 = kotlin_kotlin.$_$.h3;
  var IllegalArgumentException$IllegalArgumentException_init_$Init$_1 = kotlin_kotlin.$_$.j3;
  var IllegalArgumentException = kotlin_kotlin.$_$.z9;
  var collectionSizeOrDefault = kotlin_kotlin.$_$.e4;
  var ArrayList$ArrayList_init_$Create$ = kotlin_kotlin.$_$.o2;
  var ensureNotNull = kotlin_kotlin.$_$.ra;
  var THROW_CCE = kotlin_kotlin.$_$.da;
  var KClass = kotlin_kotlin.$_$.p8;
  var isInterface = kotlin_kotlin.$_$.v7;
  var Triple = kotlin_kotlin.$_$.ea;
  var getKClass = kotlin_kotlin.$_$.o8;
  var Pair = kotlin_kotlin.$_$.ba;
  var Map$Entry = kotlin_kotlin.$_$.t3;
  var KtMap = kotlin_kotlin.$_$.u3;
  var KtMutableMap = kotlin_kotlin.$_$.w3;
  var LinkedHashMap = kotlin_kotlin.$_$.q3;
  var HashMap = kotlin_kotlin.$_$.o3;
  var KtSet = kotlin_kotlin.$_$.y3;
  var KtMutableSet = kotlin_kotlin.$_$.x3;
  var LinkedHashSet = kotlin_kotlin.$_$.r3;
  var HashSet = kotlin_kotlin.$_$.p3;
  var Collection = kotlin_kotlin.$_$.n3;
  var KtList = kotlin_kotlin.$_$.s3;
  var KtMutableList = kotlin_kotlin.$_$.v3;
  var ArrayList = kotlin_kotlin.$_$.m3;
  var copyToArray = kotlin_kotlin.$_$.r4;
  var Result$__get_value__impl__988e58 = kotlin_kotlin.$_$.j;
  var Result$__get_isFailure__impl__57ml9p = kotlin_kotlin.$_$.i;
  var Result = kotlin_kotlin.$_$.ca;
  var staticInitializationFailureWithClassName = kotlin_kotlin.$_$.d8;
  var staticInitializationFailure = kotlin_kotlin.$_$.a6;
  var equals = kotlin_kotlin.$_$.d7;
  var getStringHashCode = kotlin_kotlin.$_$.g7;
  var isBlank = kotlin_kotlin.$_$.w8;
  var IllegalArgumentException$IllegalArgumentException_init_$Create$ = kotlin_kotlin.$_$.i3;
  var toList = kotlin_kotlin.$_$.r5;
  var ArrayList$ArrayList_init_$Create$_0 = kotlin_kotlin.$_$.p2;
  var HashSet$HashSet_init_$Create$ = kotlin_kotlin.$_$.v2;
  var toHashSet = kotlin_kotlin.$_$.p5;
  var toBooleanArray = kotlin_kotlin.$_$.o5;
  var withIndex = kotlin_kotlin.$_$.v5;
  var to = kotlin_kotlin.$_$.ab;
  var toMap = kotlin_kotlin.$_$.s5;
  var lazy_0 = kotlin_kotlin.$_$.wa;
  var contentEquals = kotlin_kotlin.$_$.f4;
  var initMetadataForObject = kotlin_kotlin.$_$.n7;
  var Long = kotlin_kotlin.$_$.aa;
  var Char = kotlin_kotlin.$_$.t9;
  var Duration$toIsoString_impl_5nxjoi = kotlin_kotlin.$_$.c;
  var Duration = kotlin_kotlin.$_$.q9;
  var Duration$Companion$getInstance = kotlin_kotlin.$_$.d2;
  var Instant = kotlin_kotlin.$_$.r9;
  var Instant$Companion$getInstance = kotlin_kotlin.$_$.e2;
  var Uuid = kotlin_kotlin.$_$.s9;
  var Uuid$Companion$getInstance = kotlin_kotlin.$_$.f2;
  var toIntOrNull = kotlin_kotlin.$_$.h9;
  var hashCode = kotlin_kotlin.$_$.h7;
  var IllegalStateException$IllegalStateException_init_$Create$ = kotlin_kotlin.$_$.k3;
  var IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$ = kotlin_kotlin.$_$.l3;
  var ArrayList$ArrayList_init_$Create$_1 = kotlin_kotlin.$_$.q2;
  var HashSet$HashSet_init_$Create$_0 = kotlin_kotlin.$_$.w2;
  var LinkedHashSet$LinkedHashSet_init_$Create$ = kotlin_kotlin.$_$.b3;
  var LinkedHashSet$LinkedHashSet_init_$Create$_0 = kotlin_kotlin.$_$.c3;
  var HashMap$HashMap_init_$Create$ = kotlin_kotlin.$_$.s2;
  var HashMap$HashMap_init_$Create$_0 = kotlin_kotlin.$_$.t2;
  var LinkedHashMap$LinkedHashMap_init_$Create$ = kotlin_kotlin.$_$.y2;
  var LinkedHashMap$LinkedHashMap_init_$Create$_0 = kotlin_kotlin.$_$.z2;
  var isArray = kotlin_kotlin.$_$.o7;
  var arrayIterator = kotlin_kotlin.$_$.t6;
  var coerceAtLeast = kotlin_kotlin.$_$.h8;
  var addAll = kotlin_kotlin.$_$.z3;
  var HashSet$HashSet_init_$Create$_1 = kotlin_kotlin.$_$.u2;
  var LinkedHashSet$LinkedHashSet_init_$Create$_1 = kotlin_kotlin.$_$.a3;
  var until = kotlin_kotlin.$_$.l8;
  var step = kotlin_kotlin.$_$.k8;
  var getValue = kotlin_kotlin.$_$.x4;
  var HashMap$HashMap_init_$Create$_1 = kotlin_kotlin.$_$.r2;
  var LinkedHashMap$LinkedHashMap_init_$Create$_1 = kotlin_kotlin.$_$.x2;
  var longArray = kotlin_kotlin.$_$.y7;
  var initMetadataForCompanion = kotlin_kotlin.$_$.j7;
  var get_lastIndex = kotlin_kotlin.$_$.c5;
  var shiftLeft = kotlin_kotlin.$_$.p6;
  var bitwiseOr = kotlin_kotlin.$_$.d6;
  var equalsLong = kotlin_kotlin.$_$.i6;
  var invert = kotlin_kotlin.$_$.k6;
  var countTrailingZeroBits = kotlin_kotlin.$_$.pa;
  var indexOf = kotlin_kotlin.$_$.y4;
  var contentToString = kotlin_kotlin.$_$.h4;
  var Enum = kotlin_kotlin.$_$.x9;
  var joinToString = kotlin_kotlin.$_$.b5;
  var toString_0 = kotlin_kotlin.$_$.za;
  var KTypeParameter = kotlin_kotlin.$_$.r8;
  var booleanArray = kotlin_kotlin.$_$.u6;
  var emptyMap = kotlin_kotlin.$_$.v4;
  var contentHashCode = kotlin_kotlin.$_$.g4;
  var Char$Companion$getInstance = kotlin_kotlin.$_$.g2;
  var isCharArray = kotlin_kotlin.$_$.r7;
  var copyOf = kotlin_kotlin.$_$.l4;
  var DoubleCompanionObject$instance = kotlin_kotlin.$_$.x1;
  var isDoubleArray = kotlin_kotlin.$_$.s7;
  var copyOf_0 = kotlin_kotlin.$_$.n4;
  var FloatCompanionObject$instance = kotlin_kotlin.$_$.y1;
  var isFloatArray = kotlin_kotlin.$_$.t7;
  var copyOf_1 = kotlin_kotlin.$_$.o4;
  var Long$Companion$getInstance = kotlin_kotlin.$_$.h2;
  var isLongArray = kotlin_kotlin.$_$.l6;
  var copyOf_2 = kotlin_kotlin.$_$.j4;
  var ULong$Companion$getInstance = kotlin_kotlin.$_$.l2;
  var ULongArray$__get_size__impl__iuihob = kotlin_kotlin.$_$.j1;
  var ULongArray = kotlin_kotlin.$_$.ja;
  var ULongArray$__get_storage__impl__wn23jt = kotlin_kotlin.$_$.k1;
  var ULongArray$__init__impl__fz0jjx = kotlin_kotlin.$_$.g1;
  var ULong$__init__impl__fjierw = kotlin_kotlin.$_$.c1;
  var ULongArray$get_impl_9mm87h = kotlin_kotlin.$_$.h1;
  var ULong$__get_data__impl__cmi1vp = kotlin_kotlin.$_$.d1;
  var IntCompanionObject$instance = kotlin_kotlin.$_$.z1;
  var isIntArray = kotlin_kotlin.$_$.u7;
  var copyOf_3 = kotlin_kotlin.$_$.q4;
  var UInt$Companion$getInstance = kotlin_kotlin.$_$.k2;
  var UIntArray$__get_size__impl__b1m232 = kotlin_kotlin.$_$.a1;
  var UIntArray = kotlin_kotlin.$_$.ha;
  var UIntArray$__get_storage__impl__setvsg = kotlin_kotlin.$_$.b1;
  var UIntArray$__init__impl__z8af7q = kotlin_kotlin.$_$.x;
  var UInt$__init__impl__unqkj9 = kotlin_kotlin.$_$.t;
  var UIntArray$get_impl_5hlxjw = kotlin_kotlin.$_$.y;
  var UInt$__get_data__impl__yvdep0 = kotlin_kotlin.$_$.u;
  var ShortCompanionObject$instance = kotlin_kotlin.$_$.a2;
  var isShortArray = kotlin_kotlin.$_$.w7;
  var copyOf_4 = kotlin_kotlin.$_$.i4;
  var UShort$Companion$getInstance = kotlin_kotlin.$_$.m2;
  var UShortArray$__get_size__impl__gijssl = kotlin_kotlin.$_$.s1;
  var UShortArray = kotlin_kotlin.$_$.la;
  var UShortArray$__get_storage__impl__odbr99 = kotlin_kotlin.$_$.t1;
  var UShortArray$__init__impl__g8f5o3 = kotlin_kotlin.$_$.p1;
  var UShort$__init__impl__7pn4oy = kotlin_kotlin.$_$.l1;
  var UShortArray$get_impl_hghiaf = kotlin_kotlin.$_$.q1;
  var UShort$__get_data__impl__lsr6bz = kotlin_kotlin.$_$.m1;
  var ByteCompanionObject$instance = kotlin_kotlin.$_$.w1;
  var isByteArray = kotlin_kotlin.$_$.q7;
  var copyOf_5 = kotlin_kotlin.$_$.m4;
  var UByte$Companion$getInstance = kotlin_kotlin.$_$.j2;
  var UByteArray$__get_size__impl__g71o8f = kotlin_kotlin.$_$.r;
  var UByteArray = kotlin_kotlin.$_$.fa;
  var UByteArray$__get_storage__impl__n13fgz = kotlin_kotlin.$_$.s;
  var UByteArray$__init__impl__r6hmvd = kotlin_kotlin.$_$.n;
  var UByte$__init__impl__jlrdug = kotlin_kotlin.$_$.k;
  var UByteArray$get_impl_5kd94x = kotlin_kotlin.$_$.p;
  var UByte$__get_data__impl__8eji49 = kotlin_kotlin.$_$.l;
  var BooleanCompanionObject$instance = kotlin_kotlin.$_$.v1;
  var isBooleanArray = kotlin_kotlin.$_$.p7;
  var copyOf_6 = kotlin_kotlin.$_$.k4;
  var charArray = kotlin_kotlin.$_$.w6;
  var ULongArray$__init__impl__fz0jjx_0 = kotlin_kotlin.$_$.f1;
  var ULongArray$set_impl_iwotcp = kotlin_kotlin.$_$.i1;
  var UIntArray$__init__impl__z8af7q_0 = kotlin_kotlin.$_$.w;
  var UIntArray$set_impl_3sgnlc = kotlin_kotlin.$_$.z;
  var UShortArray$__init__impl__g8f5o3_0 = kotlin_kotlin.$_$.o1;
  var UShortArray$set_impl_qqk3fn = kotlin_kotlin.$_$.r1;
  var UByteArray$__init__impl__r6hmvd_0 = kotlin_kotlin.$_$.o;
  var UByteArray$set_impl_eufua5 = kotlin_kotlin.$_$.q;
  var Unit = kotlin_kotlin.$_$.na;
  var trimIndent = kotlin_kotlin.$_$.p9;
  var charSequenceLength = kotlin_kotlin.$_$.z6;
  var lastOrNull = kotlin_kotlin.$_$.e5;
  var get_lastIndex_0 = kotlin_kotlin.$_$.d5;
  var UInt = kotlin_kotlin.$_$.ia;
  var ULong = kotlin_kotlin.$_$.ka;
  var UByte = kotlin_kotlin.$_$.ga;
  var UShort = kotlin_kotlin.$_$.ma;
  var noWhenBranchMatchedException = kotlin_kotlin.$_$.xa;
  var get_indices = kotlin_kotlin.$_$.a5;
  var get_indices_0 = kotlin_kotlin.$_$.z4;
  var PrimitiveClasses$getInstance = kotlin_kotlin.$_$.c2;
  var mapOf = kotlin_kotlin.$_$.i5;
  var get_js = kotlin_kotlin.$_$.x7;
  var findAssociatedObject = kotlin_kotlin.$_$.a;
  var Result$Companion$instance = kotlin_kotlin.$_$.i2;
  var Result$__init__impl__6qmjmw = kotlin_kotlin.$_$.h;
  var createFailure = kotlin_kotlin.$_$.qa;
  //endregion
  //region block: pre-declaration
  initMetadataForInterface(SerializationStrategy, 'SerializationStrategy');
  initMetadataForInterface(DeserializationStrategy, 'DeserializationStrategy');
  initMetadataForInterface(KSerializer, 'KSerializer', VOID, VOID, [SerializationStrategy, DeserializationStrategy]);
  initMetadataForClass(AbstractPolymorphicSerializer, 'AbstractPolymorphicSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(PolymorphicSerializer, 'PolymorphicSerializer', VOID, AbstractPolymorphicSerializer);
  initMetadataForClass(SerializationException, 'SerializationException', SerializationException$SerializationException_init_$Create$, IllegalArgumentException);
  initMetadataForClass(UnknownFieldException, 'UnknownFieldException', VOID, SerializationException);
  initMetadataForClass(MissingFieldException, 'MissingFieldException', VOID, SerializationException);
  function get_isNullable() {
    return false;
  }
  function get_isInline() {
    return false;
  }
  function get_annotations() {
    return emptyList();
  }
  initMetadataForInterface(SerialDescriptor, 'SerialDescriptor');
  initMetadataForClass(ContextDescriptor, 'ContextDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForClass(elementDescriptors$1);
  initMetadataForClass(elementDescriptors$$inlined$Iterable$1);
  initMetadataForClass(elementNames$1);
  initMetadataForClass(elementNames$$inlined$Iterable$1);
  initMetadataForClass(ClassSerialDescriptorBuilder, 'ClassSerialDescriptorBuilder');
  initMetadataForInterface(CachedNames, 'CachedNames');
  initMetadataForClass(SerialDescriptorImpl, 'SerialDescriptorImpl', VOID, VOID, [SerialDescriptor, CachedNames]);
  initMetadataForClass(SerialKind, 'SerialKind');
  initMetadataForObject(SerialKind$ENUM, 'ENUM', VOID, SerialKind);
  initMetadataForObject(SerialKind$CONTEXTUAL, 'CONTEXTUAL', VOID, SerialKind);
  initMetadataForClass(StructureKind, 'StructureKind', VOID, SerialKind);
  initMetadataForObject(StructureKind$CLASS, 'CLASS', VOID, StructureKind);
  initMetadataForObject(StructureKind$LIST, 'LIST', VOID, StructureKind);
  initMetadataForObject(StructureKind$MAP, 'MAP', VOID, StructureKind);
  initMetadataForObject(StructureKind$OBJECT, 'OBJECT', VOID, StructureKind);
  initMetadataForClass(PrimitiveKind, 'PrimitiveKind', VOID, SerialKind);
  initMetadataForObject(PrimitiveKind$BOOLEAN, 'BOOLEAN', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$BYTE, 'BYTE', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$CHAR, 'CHAR', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$SHORT, 'SHORT', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$INT, 'INT', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$LONG, 'LONG', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$FLOAT, 'FLOAT', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$DOUBLE, 'DOUBLE', VOID, PrimitiveKind);
  initMetadataForObject(PrimitiveKind$STRING, 'STRING', VOID, PrimitiveKind);
  initMetadataForClass(PolymorphicKind, 'PolymorphicKind', VOID, SerialKind);
  initMetadataForObject(PolymorphicKind$SEALED, 'SEALED', VOID, PolymorphicKind);
  initMetadataForObject(PolymorphicKind$OPEN, 'OPEN', VOID, PolymorphicKind);
  function decodeSerializableValue(deserializer) {
    return deserializer.uf(this);
  }
  initMetadataForInterface(Decoder, 'Decoder');
  function decodeSequentially() {
    return false;
  }
  function decodeCollectionSize(descriptor) {
    return -1;
  }
  function decodeSerializableElement$default(descriptor, index, deserializer, previousValue, $super) {
    previousValue = previousValue === VOID ? null : previousValue;
    return $super === VOID ? this.gj(descriptor, index, deserializer, previousValue) : $super.gj.call(this, descriptor, index, deserializer, previousValue);
  }
  initMetadataForInterface(CompositeDecoder, 'CompositeDecoder');
  initMetadataForClass(AbstractDecoder, 'AbstractDecoder', VOID, VOID, [Decoder, CompositeDecoder]);
  function encodeNotNullMark() {
  }
  function beginCollection(descriptor, collectionSize) {
    return this.ui(descriptor);
  }
  function encodeSerializableValue(serializer, value) {
    serializer.tf(this, value);
  }
  function encodeNullableSerializableValue(serializer, value) {
    var isNullabilitySupported = serializer.sf().tg();
    if (isNullabilitySupported) {
      return this.mk(isInterface(serializer, SerializationStrategy) ? serializer : THROW_CCE(), value);
    }
    if (value == null) {
      this.pj();
    } else {
      this.pk();
      this.mk(serializer, value);
    }
  }
  initMetadataForInterface(Encoder, 'Encoder');
  function shouldEncodeElementDefault(descriptor, index) {
    return true;
  }
  initMetadataForInterface(CompositeEncoder, 'CompositeEncoder');
  initMetadataForClass(AbstractEncoder, 'AbstractEncoder', VOID, VOID, [Encoder, CompositeEncoder]);
  initMetadataForObject(NothingSerializer_0, 'NothingSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(DurationSerializer, 'DurationSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(InstantSerializer, 'InstantSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(UuidSerializer, 'UuidSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(ListLikeDescriptor, 'ListLikeDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForClass(ArrayListClassDesc, 'ArrayListClassDesc', VOID, ListLikeDescriptor);
  initMetadataForClass(HashSetClassDesc, 'HashSetClassDesc', VOID, ListLikeDescriptor);
  initMetadataForClass(LinkedHashSetClassDesc, 'LinkedHashSetClassDesc', VOID, ListLikeDescriptor);
  initMetadataForClass(MapLikeDescriptor, 'MapLikeDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForClass(HashMapClassDesc, 'HashMapClassDesc', VOID, MapLikeDescriptor);
  initMetadataForClass(LinkedHashMapClassDesc, 'LinkedHashMapClassDesc', VOID, MapLikeDescriptor);
  initMetadataForClass(ArrayClassDesc, 'ArrayClassDesc', VOID, ListLikeDescriptor);
  initMetadataForClass(PrimitiveArrayDescriptor, 'PrimitiveArrayDescriptor', VOID, ListLikeDescriptor);
  initMetadataForClass(AbstractCollectionSerializer, 'AbstractCollectionSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(CollectionLikeSerializer, 'CollectionLikeSerializer', VOID, AbstractCollectionSerializer);
  initMetadataForClass(CollectionSerializer, 'CollectionSerializer', VOID, CollectionLikeSerializer);
  initMetadataForClass(ArrayListSerializer, 'ArrayListSerializer', VOID, CollectionSerializer);
  initMetadataForClass(HashSetSerializer, 'HashSetSerializer', VOID, CollectionSerializer);
  initMetadataForClass(LinkedHashSetSerializer, 'LinkedHashSetSerializer', VOID, CollectionSerializer);
  initMetadataForClass(MapLikeSerializer, 'MapLikeSerializer', VOID, AbstractCollectionSerializer);
  initMetadataForClass(HashMapSerializer, 'HashMapSerializer', VOID, MapLikeSerializer);
  initMetadataForClass(LinkedHashMapSerializer, 'LinkedHashMapSerializer', VOID, MapLikeSerializer);
  initMetadataForClass(ReferenceArraySerializer, 'ReferenceArraySerializer', VOID, CollectionLikeSerializer);
  initMetadataForClass(PrimitiveArraySerializer, 'PrimitiveArraySerializer', VOID, CollectionLikeSerializer);
  initMetadataForClass(PrimitiveArrayBuilder, 'PrimitiveArrayBuilder');
  initMetadataForCompanion(ElementMarker$Companion);
  initMetadataForClass(ElementMarker, 'ElementMarker');
  initMetadataForClass(EnumSerializer, 'EnumSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(PluginGeneratedSerialDescriptor, 'PluginGeneratedSerialDescriptor', VOID, VOID, [SerialDescriptor, CachedNames]);
  initMetadataForClass(EnumDescriptor, 'EnumDescriptor', VOID, PluginGeneratedSerialDescriptor);
  initMetadataForClass(InlineClassDescriptor, 'InlineClassDescriptor', VOID, PluginGeneratedSerialDescriptor);
  function typeParametersSerializers() {
    return get_EMPTY_SERIALIZER_ARRAY();
  }
  initMetadataForInterface(GeneratedSerializer, 'GeneratedSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(InlinePrimitiveDescriptor$1, VOID, VOID, VOID, [GeneratedSerializer]);
  initMetadataForObject(NoOpEncoder, 'NoOpEncoder', VOID, AbstractEncoder);
  initMetadataForObject(NothingSerialDescriptor, 'NothingSerialDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForClass(NullableSerializer, 'NullableSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(SerialDescriptorForNullable, 'SerialDescriptorForNullable', VOID, VOID, [SerialDescriptor, CachedNames]);
  initMetadataForClass(ObjectSerializer, 'ObjectSerializer', VOID, VOID, [KSerializer]);
  initMetadataForInterface(SerializerFactory, 'SerializerFactory');
  initMetadataForObject(CharArraySerializer_0, 'CharArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(DoubleArraySerializer_0, 'DoubleArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(FloatArraySerializer_0, 'FloatArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(LongArraySerializer_0, 'LongArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(ULongArraySerializer_0, 'ULongArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(IntArraySerializer_0, 'IntArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(UIntArraySerializer_0, 'UIntArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(ShortArraySerializer_0, 'ShortArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(UShortArraySerializer_0, 'UShortArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(ByteArraySerializer_0, 'ByteArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(UByteArraySerializer_0, 'UByteArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForObject(BooleanArraySerializer_0, 'BooleanArraySerializer', VOID, PrimitiveArraySerializer, [KSerializer]);
  initMetadataForClass(CharArrayBuilder, 'CharArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(DoubleArrayBuilder, 'DoubleArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(FloatArrayBuilder, 'FloatArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(LongArrayBuilder, 'LongArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(ULongArrayBuilder, 'ULongArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(IntArrayBuilder, 'IntArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(UIntArrayBuilder, 'UIntArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(ShortArrayBuilder, 'ShortArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(UShortArrayBuilder, 'UShortArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(ByteArrayBuilder, 'ByteArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(UByteArrayBuilder, 'UByteArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForClass(BooleanArrayBuilder, 'BooleanArrayBuilder', VOID, PrimitiveArrayBuilder);
  initMetadataForObject(StringSerializer, 'StringSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(PrimitiveSerialDescriptor_0, 'PrimitiveSerialDescriptor', VOID, VOID, [SerialDescriptor]);
  initMetadataForObject(IntSerializer, 'IntSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(LongSerializer, 'LongSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(ByteSerializer, 'ByteSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(ShortSerializer, 'ShortSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(CharSerializer, 'CharSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(DoubleSerializer, 'DoubleSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(FloatSerializer, 'FloatSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(BooleanSerializer, 'BooleanSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(UnitSerializer, 'UnitSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(TaggedDecoder, 'TaggedDecoder', VOID, VOID, [Decoder, CompositeDecoder]);
  initMetadataForClass(NamedValueDecoder, 'NamedValueDecoder', VOID, TaggedDecoder);
  initMetadataForClass(MapEntrySerializer$MapEntry, 'MapEntry', VOID, VOID, [Map$Entry]);
  initMetadataForClass(KeyValueSerializer, 'KeyValueSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(MapEntrySerializer_0, 'MapEntrySerializer', VOID, KeyValueSerializer);
  initMetadataForClass(PairSerializer_0, 'PairSerializer', VOID, KeyValueSerializer);
  initMetadataForClass(TripleSerializer_0, 'TripleSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(UIntSerializer, 'UIntSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(ULongSerializer, 'ULongSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(UByteSerializer, 'UByteSerializer', VOID, VOID, [KSerializer]);
  initMetadataForObject(UShortSerializer, 'UShortSerializer', VOID, VOID, [KSerializer]);
  initMetadataForClass(SerializersModule, 'SerializersModule');
  initMetadataForClass(SerialModuleImpl, 'SerialModuleImpl', VOID, SerializersModule);
  initMetadataForClass(ContextualProvider, 'ContextualProvider');
  initMetadataForClass(ContextualProvider$Argless, 'Argless', VOID, ContextualProvider);
  initMetadataForClass(ContextualProvider$WithTypeArguments, 'WithTypeArguments', VOID, ContextualProvider);
  function contextual(kClass, serializer) {
    return this.dz(kClass, SerializersModuleCollector$SerializersModuleCollector$contextual$lambda(serializer));
  }
  initMetadataForInterface(SerializersModuleCollector, 'SerializersModuleCollector');
  initMetadataForClass(SerializableWith, 'SerializableWith', VOID, VOID, VOID, VOID, 0);
  initMetadataForClass(createCache$1);
  initMetadataForClass(createParametrizedCache$1);
  //endregion
  function KSerializer() {
  }
  function SerializationStrategy() {
  }
  function DeserializationStrategy() {
  }
  function PolymorphicSerializer$PolymorphicSerializer$descriptor$delegate$lambda$lambda(this$0) {
    return function ($this$buildSerialDescriptor) {
      $this$buildSerialDescriptor.dg('type', serializer_0(StringCompanionObject$instance).sf());
      $this$buildSerialDescriptor.dg('value', buildSerialDescriptor('kotlinx.serialization.Polymorphic<' + this$0.eg_1.o() + '>', SerialKind$CONTEXTUAL$getInstance(), []));
      $this$buildSerialDescriptor.xf_1 = this$0.fg_1;
      return Unit$instance;
    };
  }
  function PolymorphicSerializer$PolymorphicSerializer$descriptor$delegate$lambda(this$0) {
    return function () {
      var tmp = PolymorphicKind$OPEN$getInstance();
      return withContext(buildSerialDescriptor('kotlinx.serialization.Polymorphic', tmp, [], PolymorphicSerializer$PolymorphicSerializer$descriptor$delegate$lambda$lambda(this$0)), this$0.eg_1);
    };
  }
  function PolymorphicSerializer$PolymorphicSerializer$_get_descriptor_$ref_nv3tcz() {
    return constructCallableReference(function (p0) {
      return p0.sf();
    }, 1, 0, 0);
  }
  function PolymorphicSerializer(baseClass) {
    AbstractPolymorphicSerializer.call(this);
    this.eg_1 = baseClass;
    this.fg_1 = emptyList();
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.gg_1 = lazy(tmp, PolymorphicSerializer$PolymorphicSerializer$descriptor$delegate$lambda(this));
  }
  protoOf(PolymorphicSerializer).hg = function () {
    return this.eg_1;
  };
  protoOf(PolymorphicSerializer).sf = function () {
    var tmp0 = this.gg_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('descriptor', 1, tmp, PolymorphicSerializer$PolymorphicSerializer$_get_descriptor_$ref_nv3tcz(), null);
    return tmp0.a2();
  };
  protoOf(PolymorphicSerializer).toString = function () {
    return 'kotlinx.serialization.PolymorphicSerializer(baseClass: ' + toString(this.eg_1) + ')';
  };
  function findPolymorphicSerializer(_this__u8e3s4, encoder, value) {
    var tmp0_elvis_lhs = _this__u8e3s4.kg(encoder, value);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      throwSubtypeNotRegistered(getKClassFromExpression(value), _this__u8e3s4.hg());
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function findPolymorphicSerializer_0(_this__u8e3s4, decoder, klassName) {
    var tmp0_elvis_lhs = _this__u8e3s4.jg(decoder, klassName);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      throwSubtypeNotRegistered_0(klassName, _this__u8e3s4.hg());
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function SerializationException$SerializationException_init_$Init$($this) {
    IllegalArgumentException$IllegalArgumentException_init_$Init$($this);
    SerializationException.call($this);
    return $this;
  }
  function SerializationException$SerializationException_init_$Create$() {
    var tmp = SerializationException$SerializationException_init_$Init$(objectCreate(protoOf(SerializationException)));
    captureStack(tmp, SerializationException$SerializationException_init_$Create$);
    return tmp;
  }
  function SerializationException$SerializationException_init_$Init$_0(message, $this) {
    IllegalArgumentException$IllegalArgumentException_init_$Init$_0(message, $this);
    SerializationException.call($this);
    return $this;
  }
  function SerializationException$SerializationException_init_$Create$_0(message) {
    var tmp = SerializationException$SerializationException_init_$Init$_0(message, objectCreate(protoOf(SerializationException)));
    captureStack(tmp, SerializationException$SerializationException_init_$Create$_0);
    return tmp;
  }
  function SerializationException$SerializationException_init_$Init$_1(message, cause, $this) {
    IllegalArgumentException$IllegalArgumentException_init_$Init$_1(message, cause, $this);
    SerializationException.call($this);
    return $this;
  }
  function SerializationException() {
    captureStack(this, SerializationException);
  }
  function UnknownFieldException$UnknownFieldException_init_$Init$(index, $this) {
    UnknownFieldException.call($this, 'An unknown field for index ' + index);
    return $this;
  }
  function UnknownFieldException$UnknownFieldException_init_$Create$(index) {
    var tmp = UnknownFieldException$UnknownFieldException_init_$Init$(index, objectCreate(protoOf(UnknownFieldException)));
    captureStack(tmp, UnknownFieldException$UnknownFieldException_init_$Create$);
    return tmp;
  }
  function UnknownFieldException(message) {
    SerializationException$SerializationException_init_$Init$_0(message, this);
    captureStack(this, UnknownFieldException);
  }
  function MissingFieldException$MissingFieldException_init_$Init$(missingFields, serialName, $this) {
    var tmp0_message = missingFields.z() === 1 ? "Field '" + missingFields.a1(0) + "' is required for type with serial name '" + serialName + "', but it was missing" : 'Fields ' + toString(missingFields) + " are required for type with serial name '" + serialName + "', but they were missing";
    MissingFieldException.call($this, tmp0_message, null, missingFields, serialName);
    return $this;
  }
  function MissingFieldException$MissingFieldException_init_$Create$(missingFields, serialName) {
    var tmp = MissingFieldException$MissingFieldException_init_$Init$(missingFields, serialName, objectCreate(protoOf(MissingFieldException)));
    captureStack(tmp, MissingFieldException$MissingFieldException_init_$Create$);
    return tmp;
  }
  function MissingFieldException(message, cause, missingFields, serialName) {
    SerializationException$SerializationException_init_$Init$_1(message, cause, this);
    captureStack(this, MissingFieldException);
    this.lg_1 = missingFields;
    this.mg_1 = serialName;
  }
  protoOf(MissingFieldException).ng = function (newMessage) {
    return new MissingFieldException(newMessage, this, this.lg_1, this.mg_1);
  };
  function serializerOrNull(_this__u8e3s4) {
    var tmp0_elvis_lhs = compiledSerializerImpl(_this__u8e3s4);
    return tmp0_elvis_lhs == null ? builtinSerializerOrNull(_this__u8e3s4) : tmp0_elvis_lhs;
  }
  function serializersForParameters(_this__u8e3s4, typeArguments, failOnMissingTypeArgSerializer) {
    var tmp;
    if (failOnMissingTypeArgSerializer) {
      // Inline function 'kotlin.collections.map' call
      // Inline function 'kotlin.collections.mapTo' call
      var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(typeArguments, 10));
      var _iterator__ex2g4s = typeArguments.t();
      while (_iterator__ex2g4s.u()) {
        var item = _iterator__ex2g4s.v();
        var tmp$ret$2 = serializer(_this__u8e3s4, item);
        destination.y(tmp$ret$2);
      }
      tmp = destination;
    } else {
      // Inline function 'kotlin.collections.map' call
      // Inline function 'kotlin.collections.mapTo' call
      var destination_0 = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(typeArguments, 10));
      var _iterator__ex2g4s_0 = typeArguments.t();
      while (_iterator__ex2g4s_0.u()) {
        var item_0 = _iterator__ex2g4s_0.v();
        var tmp0_elvis_lhs = serializerOrNull_0(_this__u8e3s4, item_0);
        var tmp_0;
        if (tmp0_elvis_lhs == null) {
          return null;
        } else {
          tmp_0 = tmp0_elvis_lhs;
        }
        var tmp$ret$5 = tmp_0;
        destination_0.y(tmp$ret$5);
      }
      tmp = destination_0;
    }
    var serializers = tmp;
    return serializers;
  }
  function parametrizedSerializerOrNull(_this__u8e3s4, serializers, elementClassifierIfArray) {
    var tmp0_elvis_lhs = builtinParametrizedSerializer(_this__u8e3s4, serializers, elementClassifierIfArray);
    return tmp0_elvis_lhs == null ? compiledParametrizedSerializer(_this__u8e3s4, serializers) : tmp0_elvis_lhs;
  }
  function serializer(_this__u8e3s4, type) {
    var tmp0_elvis_lhs = serializerByKTypeImpl(_this__u8e3s4, type, true);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      platformSpecificSerializerNotRegistered(kclass(type));
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function serializerOrNull_0(_this__u8e3s4, type) {
    return serializerByKTypeImpl(_this__u8e3s4, type, false);
  }
  function builtinParametrizedSerializer(_this__u8e3s4, serializers, elementClassifierIfArray) {
    var tmp;
    if (_this__u8e3s4.equals(getKClass(Collection)) || _this__u8e3s4.equals(getKClass(KtList)) || (_this__u8e3s4.equals(getKClass(KtMutableList)) || _this__u8e3s4.equals(getKClass(ArrayList)))) {
      tmp = new ArrayListSerializer(serializers.a1(0));
    } else if (_this__u8e3s4.equals(getKClass(HashSet))) {
      tmp = new HashSetSerializer(serializers.a1(0));
    } else if (_this__u8e3s4.equals(getKClass(KtSet)) || (_this__u8e3s4.equals(getKClass(KtMutableSet)) || _this__u8e3s4.equals(getKClass(LinkedHashSet)))) {
      tmp = new LinkedHashSetSerializer(serializers.a1(0));
    } else if (_this__u8e3s4.equals(getKClass(HashMap))) {
      tmp = new HashMapSerializer(serializers.a1(0), serializers.a1(1));
    } else if (_this__u8e3s4.equals(getKClass(KtMap)) || (_this__u8e3s4.equals(getKClass(KtMutableMap)) || _this__u8e3s4.equals(getKClass(LinkedHashMap)))) {
      tmp = new LinkedHashMapSerializer(serializers.a1(0), serializers.a1(1));
    } else if (_this__u8e3s4.equals(getKClass(Map$Entry))) {
      tmp = MapEntrySerializer(serializers.a1(0), serializers.a1(1));
    } else if (_this__u8e3s4.equals(getKClass(Pair))) {
      tmp = PairSerializer(serializers.a1(0), serializers.a1(1));
    } else if (_this__u8e3s4.equals(getKClass(Triple))) {
      tmp = TripleSerializer(serializers.a1(0), serializers.a1(1), serializers.a1(2));
    } else {
      var tmp_0;
      if (isReferenceArray(_this__u8e3s4)) {
        var tmp_1 = ensureNotNull(elementClassifierIfArray());
        tmp_0 = ArraySerializer(isInterface(tmp_1, KClass) ? tmp_1 : THROW_CCE(), serializers.a1(0));
      } else {
        tmp_0 = null;
      }
      tmp = tmp_0;
    }
    return tmp;
  }
  function compiledParametrizedSerializer(_this__u8e3s4, serializers) {
    // Inline function 'kotlin.collections.toTypedArray' call
    var tmp$ret$0 = copyToArray(serializers);
    return constructSerializerForGivenTypeArgs(_this__u8e3s4, tmp$ret$0.slice());
  }
  function serializerByKTypeImpl(_this__u8e3s4, type, failOnMissingTypeArgSerializer) {
    var rootClass = kclass(type);
    var isNullable = type.l();
    // Inline function 'kotlin.collections.map' call
    var this_0 = type.k();
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
    var _iterator__ex2g4s = this_0.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$2 = typeOrThrow(item);
      destination.y(tmp$ret$2);
    }
    var typeArguments = destination;
    var tmp;
    if (typeArguments.r()) {
      var tmp_0;
      if (isInterface_0(rootClass) && !(_this__u8e3s4.pg(rootClass) == null)) {
        tmp_0 = null;
      } else {
        tmp_0 = findCachedSerializer(rootClass, isNullable);
      }
      tmp = tmp_0;
    } else {
      var tmp_1;
      if (_this__u8e3s4.og()) {
        tmp_1 = null;
      } else {
        // Inline function 'kotlin.Result.getOrNull' call
        var this_1 = findParametrizedCachedSerializer(rootClass, typeArguments, isNullable);
        tmp_1 = Result$__get_isFailure__impl__57ml9p(this_1) ? null : Result$__get_value__impl__988e58(this_1);
      }
      tmp = tmp_1;
    }
    var cachedSerializer = tmp;
    if (!(cachedSerializer == null))
      return cachedSerializer;
    var tmp_2;
    if (typeArguments.r()) {
      var tmp0_elvis_lhs = serializerOrNull(rootClass);
      var tmp1_elvis_lhs = tmp0_elvis_lhs == null ? _this__u8e3s4.pg(rootClass) : tmp0_elvis_lhs;
      var tmp_3;
      if (tmp1_elvis_lhs == null) {
        // Inline function 'kotlinx.serialization.polymorphicIfInterface' call
        tmp_3 = isInterface_0(rootClass) ? new PolymorphicSerializer(rootClass) : null;
      } else {
        tmp_3 = tmp1_elvis_lhs;
      }
      tmp_2 = tmp_3;
    } else {
      var tmp2_elvis_lhs = serializersForParameters(_this__u8e3s4, typeArguments, failOnMissingTypeArgSerializer);
      var tmp_4;
      if (tmp2_elvis_lhs == null) {
        return null;
      } else {
        tmp_4 = tmp2_elvis_lhs;
      }
      var serializers = tmp_4;
      var tmp3_elvis_lhs = parametrizedSerializerOrNull(rootClass, serializers, serializerByKTypeImpl$lambda(typeArguments));
      var tmp4_elvis_lhs = tmp3_elvis_lhs == null ? _this__u8e3s4.qg(rootClass, serializers) : tmp3_elvis_lhs;
      var tmp_5;
      if (tmp4_elvis_lhs == null) {
        // Inline function 'kotlinx.serialization.polymorphicIfInterface' call
        tmp_5 = isInterface_0(rootClass) ? new PolymorphicSerializer(rootClass) : null;
      } else {
        tmp_5 = tmp4_elvis_lhs;
      }
      tmp_2 = tmp_5;
    }
    var contextualSerializer = tmp_2;
    var tmp_6;
    if (contextualSerializer == null) {
      tmp_6 = null;
    } else {
      // Inline function 'kotlinx.serialization.internal.cast' call
      tmp_6 = isInterface(contextualSerializer, KSerializer) ? contextualSerializer : THROW_CCE();
    }
    var tmp6_safe_receiver = tmp_6;
    return tmp6_safe_receiver == null ? null : nullable(tmp6_safe_receiver, isNullable);
  }
  function nullable(_this__u8e3s4, shouldBeNullable) {
    if (shouldBeNullable)
      return get_nullable(_this__u8e3s4);
    return isInterface(_this__u8e3s4, KSerializer) ? _this__u8e3s4 : THROW_CCE();
  }
  function serializerByKTypeImpl$lambda($typeArguments) {
    return function () {
      return $typeArguments.a1(0).j();
    };
  }
  function get_SERIALIZERS_CACHE() {
    _init_properties_SerializersCache_kt__hgwi2p();
    return SERIALIZERS_CACHE;
  }
  var SERIALIZERS_CACHE;
  function get_SERIALIZERS_CACHE_NULLABLE() {
    _init_properties_SerializersCache_kt__hgwi2p();
    return SERIALIZERS_CACHE_NULLABLE;
  }
  var SERIALIZERS_CACHE_NULLABLE;
  function get_PARAMETRIZED_SERIALIZERS_CACHE() {
    _init_properties_SerializersCache_kt__hgwi2p();
    return PARAMETRIZED_SERIALIZERS_CACHE;
  }
  var PARAMETRIZED_SERIALIZERS_CACHE;
  function get_PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE() {
    _init_properties_SerializersCache_kt__hgwi2p();
    return PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE;
  }
  var PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE;
  function findCachedSerializer(clazz, isNullable) {
    _init_properties_SerializersCache_kt__hgwi2p();
    var tmp;
    if (!isNullable) {
      var tmp0_safe_receiver = get_SERIALIZERS_CACHE().rg(clazz);
      var tmp_0;
      if (tmp0_safe_receiver == null) {
        tmp_0 = null;
      } else {
        // Inline function 'kotlinx.serialization.internal.cast' call
        tmp_0 = isInterface(tmp0_safe_receiver, KSerializer) ? tmp0_safe_receiver : THROW_CCE();
      }
      tmp = tmp_0;
    } else {
      tmp = get_SERIALIZERS_CACHE_NULLABLE().rg(clazz);
    }
    return tmp;
  }
  function findParametrizedCachedSerializer(clazz, types, isNullable) {
    _init_properties_SerializersCache_kt__hgwi2p();
    var tmp;
    if (!isNullable) {
      var tmp_0 = get_PARAMETRIZED_SERIALIZERS_CACHE().sg(clazz, types);
      tmp = new Result(tmp_0) instanceof Result ? tmp_0 : THROW_CCE();
    } else {
      tmp = get_PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE().sg(clazz, types);
    }
    return tmp;
  }
  function SERIALIZERS_CACHE$lambda(it) {
    _init_properties_SerializersCache_kt__hgwi2p();
    var tmp0_elvis_lhs = serializerOrNull(it);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      // Inline function 'kotlinx.serialization.polymorphicIfInterface' call
      tmp = isInterface_0(it) ? new PolymorphicSerializer(it) : null;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function SERIALIZERS_CACHE_NULLABLE$lambda(it) {
    _init_properties_SerializersCache_kt__hgwi2p();
    var tmp0_elvis_lhs = serializerOrNull(it);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      // Inline function 'kotlinx.serialization.polymorphicIfInterface' call
      tmp = isInterface_0(it) ? new PolymorphicSerializer(it) : null;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var tmp1_safe_receiver = tmp;
    var tmp2_safe_receiver = tmp1_safe_receiver == null ? null : get_nullable(tmp1_safe_receiver);
    var tmp_0;
    if (tmp2_safe_receiver == null) {
      tmp_0 = null;
    } else {
      // Inline function 'kotlinx.serialization.internal.cast' call
      tmp_0 = isInterface(tmp2_safe_receiver, KSerializer) ? tmp2_safe_receiver : THROW_CCE();
    }
    return tmp_0;
  }
  function PARAMETRIZED_SERIALIZERS_CACHE$lambda(clazz, types) {
    _init_properties_SerializersCache_kt__hgwi2p();
    var serializers = ensureNotNull(serializersForParameters(EmptySerializersModule_0(), types, true));
    return parametrizedSerializerOrNull(clazz, serializers, PARAMETRIZED_SERIALIZERS_CACHE$lambda$lambda(types));
  }
  function PARAMETRIZED_SERIALIZERS_CACHE$lambda$lambda($types) {
    return function () {
      return $types.a1(0).j();
    };
  }
  function PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE$lambda(clazz, types) {
    _init_properties_SerializersCache_kt__hgwi2p();
    var serializers = ensureNotNull(serializersForParameters(EmptySerializersModule_0(), types, true));
    var tmp0_safe_receiver = parametrizedSerializerOrNull(clazz, serializers, PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE$lambda$lambda(types));
    var tmp1_safe_receiver = tmp0_safe_receiver == null ? null : get_nullable(tmp0_safe_receiver);
    var tmp;
    if (tmp1_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlinx.serialization.internal.cast' call
      tmp = isInterface(tmp1_safe_receiver, KSerializer) ? tmp1_safe_receiver : THROW_CCE();
    }
    return tmp;
  }
  function PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE$lambda$lambda($types) {
    return function () {
      return $types.a1(0).j();
    };
  }
  var properties_initialized_SerializersCache_kt_q8kf25;
  function _init_properties_SerializersCache_kt__hgwi2p() {
    var state = properties_initialized_SerializersCache_kt_q8kf25;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_SerializersCache_kt_q8kf25 = 0;
    try {
      SERIALIZERS_CACHE = createCache(SERIALIZERS_CACHE$lambda);
      SERIALIZERS_CACHE_NULLABLE = createCache(SERIALIZERS_CACHE_NULLABLE$lambda);
      PARAMETRIZED_SERIALIZERS_CACHE = createParametrizedCache(PARAMETRIZED_SERIALIZERS_CACHE$lambda);
      PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE = createParametrizedCache(PARAMETRIZED_SERIALIZERS_CACHE_NULLABLE$lambda);
    } catch ($p) {
      var reason = $p;
      properties_initialized_SerializersCache_kt_q8kf25 = 2;
      staticInitializationFailure(reason);
    }
  }
  function serializer_0(_this__u8e3s4) {
    return StringSerializer$getInstance();
  }
  function serializer_1(_this__u8e3s4) {
    return UIntSerializer$getInstance();
  }
  function serializer_2(_this__u8e3s4) {
    return ULongSerializer$getInstance();
  }
  function serializer_3(_this__u8e3s4) {
    return UByteSerializer$getInstance();
  }
  function serializer_4(_this__u8e3s4) {
    return UShortSerializer$getInstance();
  }
  function get_nullable(_this__u8e3s4) {
    var tmp;
    if (_this__u8e3s4.sf().tg()) {
      tmp = isInterface(_this__u8e3s4, KSerializer) ? _this__u8e3s4 : THROW_CCE();
    } else {
      tmp = new NullableSerializer(_this__u8e3s4);
    }
    return tmp;
  }
  function serializer_5(_this__u8e3s4) {
    return IntSerializer$getInstance();
  }
  function serializer_6(_this__u8e3s4) {
    return LongSerializer$getInstance();
  }
  function serializer_7(_this__u8e3s4) {
    return ByteSerializer$getInstance();
  }
  function serializer_8(_this__u8e3s4) {
    return ShortSerializer$getInstance();
  }
  function serializer_9(_this__u8e3s4) {
    return CharSerializer$getInstance();
  }
  function CharArraySerializer() {
    return CharArraySerializer$getInstance();
  }
  function serializer_10(_this__u8e3s4) {
    return DoubleSerializer$getInstance();
  }
  function DoubleArraySerializer() {
    return DoubleArraySerializer$getInstance();
  }
  function serializer_11(_this__u8e3s4) {
    return FloatSerializer$getInstance();
  }
  function FloatArraySerializer() {
    return FloatArraySerializer$getInstance();
  }
  function LongArraySerializer() {
    return LongArraySerializer$getInstance();
  }
  function ULongArraySerializer() {
    return ULongArraySerializer$getInstance();
  }
  function IntArraySerializer() {
    return IntArraySerializer$getInstance();
  }
  function UIntArraySerializer() {
    return UIntArraySerializer$getInstance();
  }
  function ShortArraySerializer() {
    return ShortArraySerializer$getInstance();
  }
  function UShortArraySerializer() {
    return UShortArraySerializer$getInstance();
  }
  function ByteArraySerializer() {
    return ByteArraySerializer$getInstance();
  }
  function UByteArraySerializer() {
    return UByteArraySerializer$getInstance();
  }
  function serializer_12(_this__u8e3s4) {
    return BooleanSerializer$getInstance();
  }
  function BooleanArraySerializer() {
    return BooleanArraySerializer$getInstance();
  }
  function serializer_13(_this__u8e3s4) {
    return UnitSerializer$getInstance();
  }
  function NothingSerializer() {
    return NothingSerializer$getInstance();
  }
  function serializer_14(_this__u8e3s4) {
    return DurationSerializer$getInstance();
  }
  function serializer_15(_this__u8e3s4) {
    return InstantSerializer$getInstance();
  }
  function serializer_16(_this__u8e3s4) {
    return UuidSerializer$getInstance();
  }
  function MapEntrySerializer(keySerializer, valueSerializer) {
    return new MapEntrySerializer_0(keySerializer, valueSerializer);
  }
  function PairSerializer(keySerializer, valueSerializer) {
    return new PairSerializer_0(keySerializer, valueSerializer);
  }
  function TripleSerializer(aSerializer, bSerializer, cSerializer) {
    return new TripleSerializer_0(aSerializer, bSerializer, cSerializer);
  }
  function ArraySerializer(kClass, elementSerializer) {
    return new ReferenceArraySerializer(kClass, elementSerializer);
  }
  function MapSerializer(keySerializer, valueSerializer) {
    return new LinkedHashMapSerializer(keySerializer, valueSerializer);
  }
  function ListSerializer(elementSerializer) {
    return new ArrayListSerializer(elementSerializer);
  }
  function withContext(_this__u8e3s4, context) {
    return new ContextDescriptor(_this__u8e3s4, context);
  }
  function ContextDescriptor(original, kClass) {
    this.ug_1 = original;
    this.vg_1 = kClass;
    this.wg_1 = this.ug_1.xg() + '<' + this.vg_1.o() + '>';
  }
  protoOf(ContextDescriptor).xg = function () {
    return this.wg_1;
  };
  protoOf(ContextDescriptor).equals = function (other) {
    var tmp0_elvis_lhs = other instanceof ContextDescriptor ? other : null;
    var tmp;
    if (tmp0_elvis_lhs == null) {
      return false;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var another = tmp;
    return equals(this.ug_1, another.ug_1) && another.vg_1.equals(this.vg_1);
  };
  protoOf(ContextDescriptor).hashCode = function () {
    var result = this.vg_1.hashCode();
    result = imul(31, result) + getStringHashCode(this.wg_1) | 0;
    return result;
  };
  protoOf(ContextDescriptor).toString = function () {
    return 'ContextDescriptor(kClass: ' + toString(this.vg_1) + ', original: ' + toString(this.ug_1) + ')';
  };
  protoOf(ContextDescriptor).yg = function () {
    return this.ug_1.yg();
  };
  protoOf(ContextDescriptor).tg = function () {
    return this.ug_1.tg();
  };
  protoOf(ContextDescriptor).zg = function () {
    return this.ug_1.zg();
  };
  protoOf(ContextDescriptor).ah = function () {
    return this.ug_1.ah();
  };
  protoOf(ContextDescriptor).bh = function () {
    return this.ug_1.bh();
  };
  protoOf(ContextDescriptor).ch = function (index) {
    return this.ug_1.ch(index);
  };
  protoOf(ContextDescriptor).dh = function (name) {
    return this.ug_1.dh(name);
  };
  protoOf(ContextDescriptor).eh = function (index) {
    return this.ug_1.eh(index);
  };
  protoOf(ContextDescriptor).fh = function (index) {
    return this.ug_1.fh(index);
  };
  protoOf(ContextDescriptor).gh = function (index) {
    return this.ug_1.gh(index);
  };
  function getContextualDescriptor(_this__u8e3s4, descriptor) {
    var tmp0_safe_receiver = get_capturedKClass(descriptor);
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.let' call
      var tmp0_safe_receiver_0 = _this__u8e3s4.pg(tmp0_safe_receiver);
      tmp = tmp0_safe_receiver_0 == null ? null : tmp0_safe_receiver_0.sf();
    }
    return tmp;
  }
  function get_capturedKClass(_this__u8e3s4) {
    var tmp;
    if (_this__u8e3s4 instanceof ContextDescriptor) {
      tmp = _this__u8e3s4.vg_1;
    } else {
      if (_this__u8e3s4 instanceof SerialDescriptorForNullable) {
        tmp = get_capturedKClass(_this__u8e3s4.hh_1);
      } else {
        tmp = null;
      }
    }
    return tmp;
  }
  function SerialDescriptor() {
  }
  function get_elementDescriptors(_this__u8e3s4) {
    // Inline function 'kotlin.collections.Iterable' call
    return new elementDescriptors$$inlined$Iterable$1(_this__u8e3s4);
  }
  function get_elementNames(_this__u8e3s4) {
    // Inline function 'kotlin.collections.Iterable' call
    return new elementNames$$inlined$Iterable$1(_this__u8e3s4);
  }
  function elementDescriptors$1($this_elementDescriptors) {
    this.lh_1 = $this_elementDescriptors;
    this.kh_1 = $this_elementDescriptors.ah();
  }
  protoOf(elementDescriptors$1).u = function () {
    return this.kh_1 > 0;
  };
  protoOf(elementDescriptors$1).v = function () {
    var tmp = this.lh_1.ah();
    var _unary__edvuaz = this.kh_1;
    this.kh_1 = _unary__edvuaz - 1 | 0;
    return this.lh_1.fh(tmp - _unary__edvuaz | 0);
  };
  function elementDescriptors$$inlined$Iterable$1($this_elementDescriptors) {
    this.mh_1 = $this_elementDescriptors;
  }
  protoOf(elementDescriptors$$inlined$Iterable$1).t = function () {
    return new elementDescriptors$1(this.mh_1);
  };
  function elementNames$1($this_elementNames) {
    this.oh_1 = $this_elementNames;
    this.nh_1 = $this_elementNames.ah();
  }
  protoOf(elementNames$1).u = function () {
    return this.nh_1 > 0;
  };
  protoOf(elementNames$1).v = function () {
    var tmp = this.oh_1.ah();
    var _unary__edvuaz = this.nh_1;
    this.nh_1 = _unary__edvuaz - 1 | 0;
    return this.oh_1.ch(tmp - _unary__edvuaz | 0);
  };
  function elementNames$$inlined$Iterable$1($this_elementNames) {
    this.ph_1 = $this_elementNames;
  }
  protoOf(elementNames$$inlined$Iterable$1).t = function () {
    return new elementNames$1(this.ph_1);
  };
  function buildSerialDescriptor(serialName, kind, typeParameters, builder) {
    var tmp;
    if (builder === VOID) {
      tmp = buildSerialDescriptor$lambda;
    } else {
      tmp = builder;
    }
    builder = tmp;
    // Inline function 'kotlin.text.isNotBlank' call
    // Inline function 'kotlin.require' call
    if (!!isBlank(serialName)) {
      var message = 'Blank serial names are prohibited';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    // Inline function 'kotlin.require' call
    if (!!equals(kind, StructureKind$CLASS$getInstance())) {
      var message_0 = "For StructureKind.CLASS please use 'buildClassSerialDescriptor' instead";
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message_0));
    }
    var sdBuilder = new ClassSerialDescriptorBuilder(serialName);
    builder(sdBuilder);
    return new SerialDescriptorImpl(serialName, kind, sdBuilder.yf_1.z(), toList(typeParameters), sdBuilder);
  }
  function ClassSerialDescriptorBuilder(serialName) {
    this.vf_1 = serialName;
    this.wf_1 = false;
    this.xf_1 = emptyList();
    this.yf_1 = ArrayList$ArrayList_init_$Create$_0();
    this.zf_1 = HashSet$HashSet_init_$Create$();
    this.ag_1 = ArrayList$ArrayList_init_$Create$_0();
    this.bg_1 = ArrayList$ArrayList_init_$Create$_0();
    this.cg_1 = ArrayList$ArrayList_init_$Create$_0();
  }
  protoOf(ClassSerialDescriptorBuilder).qh = function (elementName, descriptor, annotations, isOptional) {
    // Inline function 'kotlin.require' call
    if (!this.zf_1.y(elementName)) {
      var message = "Element with name '" + elementName + "' is already registered in " + this.vf_1;
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    // Inline function 'kotlin.collections.plusAssign' call
    this.yf_1.y(elementName);
    // Inline function 'kotlin.collections.plusAssign' call
    this.ag_1.y(descriptor);
    // Inline function 'kotlin.collections.plusAssign' call
    this.bg_1.y(annotations);
    // Inline function 'kotlin.collections.plusAssign' call
    this.cg_1.y(isOptional);
  };
  protoOf(ClassSerialDescriptorBuilder).dg = function (elementName, descriptor, annotations, isOptional, $super) {
    annotations = annotations === VOID ? emptyList() : annotations;
    isOptional = isOptional === VOID ? false : isOptional;
    var tmp;
    if ($super === VOID) {
      this.qh(elementName, descriptor, annotations, isOptional);
      tmp = Unit$instance;
    } else {
      tmp = $super.qh.call(this, elementName, descriptor, annotations, isOptional);
    }
    return tmp;
  };
  function SerialDescriptorImpl$_get__hashCode__18ueju($this) {
    var tmp0 = $this.ci_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('_hashCode', 1, tmp, SerialDescriptorImpl$SerialDescriptorImpl$_get__hashCode_$ref_ljpskm(), null);
    return tmp0.a2();
  }
  function SerialDescriptorImpl$SerialDescriptorImpl$_hashCode$delegate$lambda(this$0) {
    return function () {
      return hashCodeImpl(this$0, this$0.bi_1);
    };
  }
  function SerialDescriptorImpl$SerialDescriptorImpl$_get__hashCode_$ref_ljpskm() {
    return constructCallableReference(function (p0) {
      return SerialDescriptorImpl$_get__hashCode__18ueju(p0);
    }, 1, 0, 1);
  }
  function SerialDescriptorImpl(serialName, kind, elementsCount, typeParameters, builder) {
    this.rh_1 = serialName;
    this.sh_1 = kind;
    this.th_1 = elementsCount;
    this.uh_1 = builder.xf_1;
    this.vh_1 = toHashSet(builder.yf_1);
    // Inline function 'kotlin.collections.toTypedArray' call
    var this_0 = builder.yf_1;
    this.wh_1 = copyToArray(this_0);
    this.xh_1 = compactArray(builder.ag_1);
    // Inline function 'kotlin.collections.toTypedArray' call
    var this_1 = builder.bg_1;
    this.yh_1 = copyToArray(this_1);
    this.zh_1 = toBooleanArray(builder.cg_1);
    // Inline function 'kotlin.collections.map' call
    var this_2 = withIndex(this.wh_1);
    // Inline function 'kotlin.collections.mapTo' call
    var destination = ArrayList$ArrayList_init_$Create$(collectionSizeOrDefault(this_2, 10));
    var _iterator__ex2g4s = this_2.t();
    while (_iterator__ex2g4s.u()) {
      var item = _iterator__ex2g4s.v();
      var tmp$ret$4 = to(item.na_1, item.ma_1);
      destination.y(tmp$ret$4);
    }
    this.ai_1 = toMap(destination);
    this.bi_1 = compactArray(typeParameters);
    this.ci_1 = lazy_0(SerialDescriptorImpl$SerialDescriptorImpl$_hashCode$delegate$lambda(this));
  }
  protoOf(SerialDescriptorImpl).xg = function () {
    return this.rh_1;
  };
  protoOf(SerialDescriptorImpl).yg = function () {
    return this.sh_1;
  };
  protoOf(SerialDescriptorImpl).ah = function () {
    return this.th_1;
  };
  protoOf(SerialDescriptorImpl).bh = function () {
    return this.uh_1;
  };
  protoOf(SerialDescriptorImpl).di = function () {
    return this.vh_1;
  };
  protoOf(SerialDescriptorImpl).ch = function (index) {
    return getChecked(this.wh_1, index);
  };
  protoOf(SerialDescriptorImpl).dh = function (name) {
    var tmp0_elvis_lhs = this.ai_1.d2(name);
    return tmp0_elvis_lhs == null ? -3 : tmp0_elvis_lhs;
  };
  protoOf(SerialDescriptorImpl).eh = function (index) {
    return getChecked(this.yh_1, index);
  };
  protoOf(SerialDescriptorImpl).fh = function (index) {
    return getChecked(this.xh_1, index);
  };
  protoOf(SerialDescriptorImpl).gh = function (index) {
    return getChecked_0(this.zh_1, index);
  };
  protoOf(SerialDescriptorImpl).equals = function (other) {
    var tmp$ret$0;
    $l$block_5: {
      // Inline function 'kotlinx.serialization.internal.equalsImpl' call
      if (this === other) {
        tmp$ret$0 = true;
        break $l$block_5;
      }
      if (!(other instanceof SerialDescriptorImpl)) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(this.xg() === other.xg())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!contentEquals(this.bi_1, other.bi_1)) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(this.ah() === other.ah())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      var inductionVariable = 0;
      var last = this.ah();
      if (inductionVariable < last)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          if (!(this.fh(index).xg() === other.fh(index).xg())) {
            tmp$ret$0 = false;
            break $l$block_5;
          }
          if (!equals(this.fh(index).yg(), other.fh(index).yg())) {
            tmp$ret$0 = false;
            break $l$block_5;
          }
        }
         while (inductionVariable < last);
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  };
  protoOf(SerialDescriptorImpl).hashCode = function () {
    return SerialDescriptorImpl$_get__hashCode__18ueju(this);
  };
  protoOf(SerialDescriptorImpl).toString = function () {
    return toStringImpl(this);
  };
  function buildClassSerialDescriptor(serialName, typeParameters, builderAction) {
    var tmp;
    if (builderAction === VOID) {
      tmp = buildClassSerialDescriptor$lambda;
    } else {
      tmp = builderAction;
    }
    builderAction = tmp;
    // Inline function 'kotlin.text.isNotBlank' call
    // Inline function 'kotlin.require' call
    if (!!isBlank(serialName)) {
      var message = 'Blank serial names are prohibited';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    var sdBuilder = new ClassSerialDescriptorBuilder(serialName);
    builderAction(sdBuilder);
    return new SerialDescriptorImpl(serialName, StructureKind$CLASS$getInstance(), sdBuilder.yf_1.z(), toList(typeParameters), sdBuilder);
  }
  function PrimitiveSerialDescriptor(serialName, kind) {
    // Inline function 'kotlin.text.isNotBlank' call
    // Inline function 'kotlin.require' call
    if (!!isBlank(serialName)) {
      var message = 'Blank serial names are prohibited';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    return PrimitiveDescriptorSafe(serialName, kind);
  }
  function buildSerialDescriptor$lambda(_this__u8e3s4) {
    return Unit$instance;
  }
  function buildClassSerialDescriptor$lambda(_this__u8e3s4) {
    return Unit$instance;
  }
  var SerialKind$ENUM$instance;
  function SerialKind$ENUM$getInstance() {
    if (SerialKind$ENUM$instance == null)
      new SerialKind$ENUM();
    return SerialKind$ENUM$instance;
  }
  var SerialKind$CONTEXTUAL$instance;
  function SerialKind$CONTEXTUAL$getInstance() {
    if (SerialKind$CONTEXTUAL$instance == null)
      new SerialKind$CONTEXTUAL();
    return SerialKind$CONTEXTUAL$instance;
  }
  function SerialKind$ENUM() {
    SerialKind$ENUM$instance = this;
    SerialKind.call(this);
  }
  function SerialKind$CONTEXTUAL() {
    SerialKind$CONTEXTUAL$instance = this;
    SerialKind.call(this);
  }
  function SerialKind() {
  }
  protoOf(SerialKind).toString = function () {
    return ensureNotNull(getKClassFromExpression(this).o());
  };
  protoOf(SerialKind).hashCode = function () {
    return getStringHashCode(this.toString());
  };
  var StructureKind$CLASS$instance;
  function StructureKind$CLASS$getInstance() {
    if (StructureKind$CLASS$instance == null)
      new StructureKind$CLASS();
    return StructureKind$CLASS$instance;
  }
  var StructureKind$LIST$instance;
  function StructureKind$LIST$getInstance() {
    if (StructureKind$LIST$instance == null)
      new StructureKind$LIST();
    return StructureKind$LIST$instance;
  }
  var StructureKind$MAP$instance;
  function StructureKind$MAP$getInstance() {
    if (StructureKind$MAP$instance == null)
      new StructureKind$MAP();
    return StructureKind$MAP$instance;
  }
  var StructureKind$OBJECT$instance;
  function StructureKind$OBJECT$getInstance() {
    if (StructureKind$OBJECT$instance == null)
      new StructureKind$OBJECT();
    return StructureKind$OBJECT$instance;
  }
  function StructureKind$CLASS() {
    StructureKind$CLASS$instance = this;
    StructureKind.call(this);
  }
  function StructureKind$LIST() {
    StructureKind$LIST$instance = this;
    StructureKind.call(this);
  }
  function StructureKind$MAP() {
    StructureKind$MAP$instance = this;
    StructureKind.call(this);
  }
  function StructureKind$OBJECT() {
    StructureKind$OBJECT$instance = this;
    StructureKind.call(this);
  }
  function StructureKind() {
    SerialKind.call(this);
  }
  var PrimitiveKind$BOOLEAN$instance;
  function PrimitiveKind$BOOLEAN$getInstance() {
    if (PrimitiveKind$BOOLEAN$instance == null)
      new PrimitiveKind$BOOLEAN();
    return PrimitiveKind$BOOLEAN$instance;
  }
  var PrimitiveKind$BYTE$instance;
  function PrimitiveKind$BYTE$getInstance() {
    if (PrimitiveKind$BYTE$instance == null)
      new PrimitiveKind$BYTE();
    return PrimitiveKind$BYTE$instance;
  }
  var PrimitiveKind$CHAR$instance;
  function PrimitiveKind$CHAR$getInstance() {
    if (PrimitiveKind$CHAR$instance == null)
      new PrimitiveKind$CHAR();
    return PrimitiveKind$CHAR$instance;
  }
  var PrimitiveKind$SHORT$instance;
  function PrimitiveKind$SHORT$getInstance() {
    if (PrimitiveKind$SHORT$instance == null)
      new PrimitiveKind$SHORT();
    return PrimitiveKind$SHORT$instance;
  }
  var PrimitiveKind$INT$instance;
  function PrimitiveKind$INT$getInstance() {
    if (PrimitiveKind$INT$instance == null)
      new PrimitiveKind$INT();
    return PrimitiveKind$INT$instance;
  }
  var PrimitiveKind$LONG$instance;
  function PrimitiveKind$LONG$getInstance() {
    if (PrimitiveKind$LONG$instance == null)
      new PrimitiveKind$LONG();
    return PrimitiveKind$LONG$instance;
  }
  var PrimitiveKind$FLOAT$instance;
  function PrimitiveKind$FLOAT$getInstance() {
    if (PrimitiveKind$FLOAT$instance == null)
      new PrimitiveKind$FLOAT();
    return PrimitiveKind$FLOAT$instance;
  }
  var PrimitiveKind$DOUBLE$instance;
  function PrimitiveKind$DOUBLE$getInstance() {
    if (PrimitiveKind$DOUBLE$instance == null)
      new PrimitiveKind$DOUBLE();
    return PrimitiveKind$DOUBLE$instance;
  }
  var PrimitiveKind$STRING$instance;
  function PrimitiveKind$STRING$getInstance() {
    if (PrimitiveKind$STRING$instance == null)
      new PrimitiveKind$STRING();
    return PrimitiveKind$STRING$instance;
  }
  function PrimitiveKind$BOOLEAN() {
    PrimitiveKind$BOOLEAN$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$BYTE() {
    PrimitiveKind$BYTE$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$CHAR() {
    PrimitiveKind$CHAR$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$SHORT() {
    PrimitiveKind$SHORT$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$INT() {
    PrimitiveKind$INT$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$LONG() {
    PrimitiveKind$LONG$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$FLOAT() {
    PrimitiveKind$FLOAT$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$DOUBLE() {
    PrimitiveKind$DOUBLE$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind$STRING() {
    PrimitiveKind$STRING$instance = this;
    PrimitiveKind.call(this);
  }
  function PrimitiveKind() {
    SerialKind.call(this);
  }
  var PolymorphicKind$SEALED$instance;
  function PolymorphicKind$SEALED$getInstance() {
    if (PolymorphicKind$SEALED$instance == null)
      new PolymorphicKind$SEALED();
    return PolymorphicKind$SEALED$instance;
  }
  var PolymorphicKind$OPEN$instance;
  function PolymorphicKind$OPEN$getInstance() {
    if (PolymorphicKind$OPEN$instance == null)
      new PolymorphicKind$OPEN();
    return PolymorphicKind$OPEN$instance;
  }
  function PolymorphicKind$SEALED() {
    PolymorphicKind$SEALED$instance = this;
    PolymorphicKind.call(this);
  }
  function PolymorphicKind$OPEN() {
    PolymorphicKind$OPEN$instance = this;
    PolymorphicKind.call(this);
  }
  function PolymorphicKind() {
    SerialKind.call(this);
  }
  var AbstractDecoder$static_init_state;
  function AbstractDecoder$static_init() {
    var state = AbstractDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(AbstractDecoder);
    }
    AbstractDecoder$static_init_state = 0;
  }
  function AbstractDecoder() {
    AbstractDecoder$static_init();
  }
  protoOf(AbstractDecoder).ei = function () {
    throw SerializationException$SerializationException_init_$Create$_0(toString(getKClassFromExpression(this)) + " can't retrieve untyped values");
  };
  protoOf(AbstractDecoder).fi = function () {
    return true;
  };
  protoOf(AbstractDecoder).gi = function () {
    return null;
  };
  protoOf(AbstractDecoder).hi = function () {
    var tmp = this.ei();
    return typeof tmp === 'boolean' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).ii = function () {
    var tmp = this.ei();
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).ji = function () {
    var tmp = this.ei();
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).ki = function () {
    var tmp = this.ei();
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).li = function () {
    var tmp = this.ei();
    return tmp instanceof Long ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).mi = function () {
    var tmp = this.ei();
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).ni = function () {
    var tmp = this.ei();
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).oi = function () {
    var tmp = this.ei();
    return tmp instanceof Char ? tmp.l1_1 : THROW_CCE();
  };
  protoOf(AbstractDecoder).pi = function () {
    var tmp = this.ei();
    return typeof tmp === 'string' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).qi = function (enumDescriptor) {
    var tmp = this.ei();
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(AbstractDecoder).ri = function (descriptor) {
    return this;
  };
  protoOf(AbstractDecoder).si = function (deserializer, previousValue) {
    return this.ti(deserializer);
  };
  protoOf(AbstractDecoder).ui = function (descriptor) {
    return this;
  };
  protoOf(AbstractDecoder).vi = function (descriptor) {
  };
  protoOf(AbstractDecoder).wi = function (descriptor, index) {
    return this.hi();
  };
  protoOf(AbstractDecoder).xi = function (descriptor, index) {
    return this.ii();
  };
  protoOf(AbstractDecoder).yi = function (descriptor, index) {
    return this.ji();
  };
  protoOf(AbstractDecoder).zi = function (descriptor, index) {
    return this.ki();
  };
  protoOf(AbstractDecoder).aj = function (descriptor, index) {
    return this.li();
  };
  protoOf(AbstractDecoder).bj = function (descriptor, index) {
    return this.mi();
  };
  protoOf(AbstractDecoder).cj = function (descriptor, index) {
    return this.ni();
  };
  protoOf(AbstractDecoder).dj = function (descriptor, index) {
    return this.oi();
  };
  protoOf(AbstractDecoder).ej = function (descriptor, index) {
    return this.pi();
  };
  protoOf(AbstractDecoder).fj = function (descriptor, index) {
    return this.ri(descriptor.fh(index));
  };
  protoOf(AbstractDecoder).gj = function (descriptor, index, deserializer, previousValue) {
    return this.si(deserializer, previousValue);
  };
  protoOf(AbstractDecoder).ij = function (descriptor, index, deserializer, previousValue) {
    // Inline function 'kotlinx.serialization.encoding.decodeIfNullable' call
    var isNullabilitySupported = deserializer.sf().tg();
    var tmp;
    if (isNullabilitySupported || this.fi()) {
      tmp = this.si(deserializer, previousValue);
    } else {
      tmp = this.gi();
    }
    return tmp;
  };
  function AbstractEncoder() {
  }
  protoOf(AbstractEncoder).ui = function (descriptor) {
    return this;
  };
  protoOf(AbstractEncoder).vi = function (descriptor) {
  };
  protoOf(AbstractEncoder).nj = function (descriptor, index) {
    return true;
  };
  protoOf(AbstractEncoder).oj = function (value) {
    throw SerializationException$SerializationException_init_$Create$_0('Non-serializable ' + toString(getKClassFromExpression(value)) + ' is not supported by ' + toString(getKClassFromExpression(this)) + ' encoder');
  };
  protoOf(AbstractEncoder).pj = function () {
    throw SerializationException$SerializationException_init_$Create$_0("'null' is not supported by default");
  };
  protoOf(AbstractEncoder).qj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).rj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).sj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).tj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).uj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).vj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).wj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).xj = function (value) {
    return this.oj(new Char(value));
  };
  protoOf(AbstractEncoder).yj = function (value) {
    return this.oj(value);
  };
  protoOf(AbstractEncoder).zj = function (enumDescriptor, index) {
    return this.oj(index);
  };
  protoOf(AbstractEncoder).ak = function (descriptor) {
    return this;
  };
  protoOf(AbstractEncoder).bk = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.qj(value);
    }
  };
  protoOf(AbstractEncoder).ck = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.rj(value);
    }
  };
  protoOf(AbstractEncoder).dk = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.sj(value);
    }
  };
  protoOf(AbstractEncoder).ek = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.tj(value);
    }
  };
  protoOf(AbstractEncoder).fk = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.uj(value);
    }
  };
  protoOf(AbstractEncoder).gk = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.vj(value);
    }
  };
  protoOf(AbstractEncoder).hk = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.wj(value);
    }
  };
  protoOf(AbstractEncoder).ik = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.xj(value);
    }
  };
  protoOf(AbstractEncoder).jk = function (descriptor, index, value) {
    if (this.nj(descriptor, index)) {
      this.yj(value);
    }
  };
  protoOf(AbstractEncoder).kk = function (descriptor, index) {
    return this.nj(descriptor, index) ? this.ak(descriptor.fh(index)) : NoOpEncoder$getInstance();
  };
  protoOf(AbstractEncoder).lk = function (descriptor, index, serializer, value) {
    if (this.nj(descriptor, index)) {
      this.mk(serializer, value);
    }
  };
  protoOf(AbstractEncoder).nk = function (descriptor, index, serializer, value) {
    if (this.nj(descriptor, index)) {
      this.ok(serializer, value);
    }
  };
  function Decoder() {
  }
  function CompositeDecoder() {
  }
  function Encoder() {
  }
  function CompositeEncoder() {
  }
  function AbstractPolymorphicSerializer$decodeSequentially($this, compositeDecoder) {
    var klassName = compositeDecoder.ej($this.sf(), 0);
    var serializer = findPolymorphicSerializer_0($this, compositeDecoder, klassName);
    return compositeDecoder.hj($this.sf(), 1, serializer);
  }
  function AbstractPolymorphicSerializer() {
  }
  protoOf(AbstractPolymorphicSerializer).ig = function (encoder, value) {
    var actualSerializer = findPolymorphicSerializer(this, encoder, value);
    // Inline function 'kotlinx.serialization.encoding.encodeStructure' call
    var descriptor = this.sf();
    var composite = encoder.ui(descriptor);
    composite.jk(this.sf(), 0, actualSerializer.sf().xg());
    var tmp = this.sf();
    // Inline function 'kotlinx.serialization.internal.cast' call
    var tmp$ret$2 = isInterface(actualSerializer, SerializationStrategy) ? actualSerializer : THROW_CCE();
    composite.lk(tmp, 1, tmp$ret$2, value);
    composite.vi(descriptor);
  };
  protoOf(AbstractPolymorphicSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.ig(encoder, tmp);
  };
  protoOf(AbstractPolymorphicSerializer).uf = function (decoder) {
    // Inline function 'kotlinx.serialization.encoding.decodeStructure' call
    var descriptor = this.sf();
    var composite = decoder.ui(descriptor);
    var tmp$ret$1;
    $l$block: {
      var klassName = null;
      var value = null;
      if (composite.kj()) {
        tmp$ret$1 = AbstractPolymorphicSerializer$decodeSequentially(this, composite);
        break $l$block;
      }
      mainLoop: while (true) {
        var index = composite.lj(this.sf());
        switch (index) {
          case -1:
            break mainLoop;
          case 0:
            klassName = composite.ej(this.sf(), index);
            break;
          case 1:
            var tmp0 = klassName;
            var tmp$ret$2;
            $l$block_0: {
              // Inline function 'kotlin.requireNotNull' call
              if (tmp0 == null) {
                var message = 'Cannot read polymorphic value before its type token';
                throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
              } else {
                tmp$ret$2 = tmp0;
                break $l$block_0;
              }
            }

            klassName = tmp$ret$2;
            var serializer = findPolymorphicSerializer_0(this, composite, klassName);
            value = composite.hj(this.sf(), index, serializer);
            break;
          default:
            var tmp0_elvis_lhs = klassName;
            throw SerializationException$SerializationException_init_$Create$_0('Invalid index in polymorphic deserialization of ' + (tmp0_elvis_lhs == null ? 'unknown class' : tmp0_elvis_lhs) + ('\n Expected 0, 1 or DECODE_DONE(-1), but found ' + index));
        }
      }
      var tmp0_0 = value;
      var tmp$ret$4;
      $l$block_1: {
        // Inline function 'kotlin.requireNotNull' call
        if (tmp0_0 == null) {
          var message_0 = 'Polymorphic value has not been read for class ' + klassName;
          throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message_0));
        } else {
          tmp$ret$4 = tmp0_0;
          break $l$block_1;
        }
      }
      var tmp = tmp$ret$4;
      tmp$ret$1 = !(tmp == null) ? tmp : THROW_CCE();
    }
    var result = tmp$ret$1;
    composite.vi(descriptor);
    return result;
  };
  protoOf(AbstractPolymorphicSerializer).jg = function (decoder, klassName) {
    return decoder.jj().sk(this.hg(), klassName);
  };
  protoOf(AbstractPolymorphicSerializer).kg = function (encoder, value) {
    return encoder.jj().tk(this.hg(), value);
  };
  function throwSubtypeNotRegistered(subClass, baseClass) {
    var tmp0_elvis_lhs = subClass.o();
    throwSubtypeNotRegistered_0(tmp0_elvis_lhs == null ? toString(subClass) : tmp0_elvis_lhs, baseClass);
  }
  function throwSubtypeNotRegistered_0(subClassName, baseClass) {
    var scope = "in the polymorphic scope of '" + baseClass.o() + "'";
    throw SerializationException$SerializationException_init_$Create$_0(subClassName == null ? 'Class discriminator was missing and no default serializers were registered ' + scope + '.' : "Serializer for subclass '" + subClassName + "' is not found " + scope + '.\n' + ("Check if class with serial name '" + subClassName + "' exists and serializer is registered in a corresponding SerializersModule.\n") + ("To be registered automatically, class '" + subClassName + "' has to be '@Serializable', and the base class '" + baseClass.o() + "' has to be sealed and '@Serializable'."));
  }
  var NothingSerializer$instance;
  function NothingSerializer$getInstance() {
    if (NothingSerializer$instance == null)
      new NothingSerializer_0();
    return NothingSerializer$instance;
  }
  function NothingSerializer_0() {
    NothingSerializer$instance = this;
    this.uk_1 = NothingSerialDescriptor$getInstance();
  }
  protoOf(NothingSerializer_0).sf = function () {
    return this.uk_1;
  };
  protoOf(NothingSerializer_0).vk = function (encoder, value) {
    throw SerializationException$SerializationException_init_$Create$_0("'kotlin.Nothing' cannot be serialized");
  };
  protoOf(NothingSerializer_0).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    var tmp_0;
    if (false) {
      tmp_0 = tmp;
    } else {
      tmp_0 = THROW_CCE();
    }
    return this.vk(encoder, tmp_0);
  };
  protoOf(NothingSerializer_0).uf = function (decoder) {
    throw SerializationException$SerializationException_init_$Create$_0("'kotlin.Nothing' does not have instances");
  };
  var DurationSerializer$instance;
  function DurationSerializer$getInstance() {
    if (DurationSerializer$instance == null)
      new DurationSerializer();
    return DurationSerializer$instance;
  }
  function DurationSerializer() {
    DurationSerializer$instance = this;
    this.wk_1 = new PrimitiveSerialDescriptor_0('kotlin.time.Duration', PrimitiveKind$STRING$getInstance());
  }
  protoOf(DurationSerializer).sf = function () {
    return this.wk_1;
  };
  protoOf(DurationSerializer).xk = function (encoder, value) {
    encoder.yj(Duration$toIsoString_impl_5nxjoi(value));
  };
  protoOf(DurationSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.xk(encoder, tmp instanceof Duration ? tmp.fc_1 : THROW_CCE());
  };
  protoOf(DurationSerializer).yk = function (decoder) {
    return Duration$Companion$getInstance().gc(decoder.pi());
  };
  protoOf(DurationSerializer).uf = function (decoder) {
    return new Duration(this.yk(decoder));
  };
  var InstantSerializer$instance;
  function InstantSerializer$getInstance() {
    if (InstantSerializer$instance == null)
      new InstantSerializer();
    return InstantSerializer$instance;
  }
  function InstantSerializer() {
    InstantSerializer$instance = this;
    this.zk_1 = new PrimitiveSerialDescriptor_0('kotlin.time.Instant', PrimitiveKind$STRING$getInstance());
  }
  protoOf(InstantSerializer).sf = function () {
    return this.zk_1;
  };
  protoOf(InstantSerializer).al = function (encoder, value) {
    encoder.yj(value.toString());
  };
  protoOf(InstantSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.al(encoder, tmp instanceof Instant ? tmp : THROW_CCE());
  };
  protoOf(InstantSerializer).uf = function (decoder) {
    return Instant$Companion$getInstance().sc(decoder.pi());
  };
  var UuidSerializer$instance;
  function UuidSerializer$getInstance() {
    if (UuidSerializer$instance == null)
      new UuidSerializer();
    return UuidSerializer$instance;
  }
  function UuidSerializer() {
    UuidSerializer$instance = this;
    this.bl_1 = new PrimitiveSerialDescriptor_0('kotlin.uuid.Uuid', PrimitiveKind$STRING$getInstance());
  }
  protoOf(UuidSerializer).sf = function () {
    return this.bl_1;
  };
  protoOf(UuidSerializer).cl = function (encoder, value) {
    encoder.yj(value.toString());
  };
  protoOf(UuidSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.cl(encoder, tmp instanceof Uuid ? tmp : THROW_CCE());
  };
  protoOf(UuidSerializer).uf = function (decoder) {
    return Uuid$Companion$getInstance().zd(decoder.pi());
  };
  function CachedNames() {
  }
  function ArrayListClassDesc(elementDesc) {
    ListLikeDescriptor.call(this, elementDesc);
  }
  protoOf(ArrayListClassDesc).xg = function () {
    return 'kotlin.collections.ArrayList';
  };
  function HashSetClassDesc(elementDesc) {
    ListLikeDescriptor.call(this, elementDesc);
  }
  protoOf(HashSetClassDesc).xg = function () {
    return 'kotlin.collections.HashSet';
  };
  function LinkedHashSetClassDesc(elementDesc) {
    ListLikeDescriptor.call(this, elementDesc);
  }
  protoOf(LinkedHashSetClassDesc).xg = function () {
    return 'kotlin.collections.LinkedHashSet';
  };
  function HashMapClassDesc(keyDesc, valueDesc) {
    MapLikeDescriptor.call(this, 'kotlin.collections.HashMap', keyDesc, valueDesc);
  }
  function LinkedHashMapClassDesc(keyDesc, valueDesc) {
    MapLikeDescriptor.call(this, 'kotlin.collections.LinkedHashMap', keyDesc, valueDesc);
  }
  function ArrayClassDesc(elementDesc) {
    ListLikeDescriptor.call(this, elementDesc);
  }
  protoOf(ArrayClassDesc).xg = function () {
    return 'kotlin.Array';
  };
  function ListLikeDescriptor(elementDescriptor) {
    this.fl_1 = elementDescriptor;
    this.gl_1 = 1;
  }
  protoOf(ListLikeDescriptor).yg = function () {
    return StructureKind$LIST$getInstance();
  };
  protoOf(ListLikeDescriptor).ah = function () {
    return this.gl_1;
  };
  protoOf(ListLikeDescriptor).ch = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return index.toString();
  };
  protoOf(ListLikeDescriptor).dh = function (name) {
    var tmp0_safe_receiver = toIntOrNull(name);
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.takeIf' call
      var tmp_0;
      if (tmp0_safe_receiver >= 0) {
        tmp_0 = tmp0_safe_receiver;
      } else {
        tmp_0 = null;
      }
      tmp = tmp_0;
    }
    var tmp1_elvis_lhs = tmp;
    return tmp1_elvis_lhs == null ? -3 : tmp1_elvis_lhs;
  };
  protoOf(ListLikeDescriptor).gh = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return false;
  };
  protoOf(ListLikeDescriptor).eh = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return emptyList();
  };
  protoOf(ListLikeDescriptor).fh = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return this.fl_1;
  };
  protoOf(ListLikeDescriptor).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof ListLikeDescriptor))
      return false;
    if (equals(this.fl_1, other.fl_1) && this.xg() === other.xg())
      return true;
    return false;
  };
  protoOf(ListLikeDescriptor).hashCode = function () {
    return imul(hashCode(this.fl_1), 31) + getStringHashCode(this.xg()) | 0;
  };
  protoOf(ListLikeDescriptor).toString = function () {
    return this.xg() + '(' + toString(this.fl_1) + ')';
  };
  function MapLikeDescriptor(serialName, keyDescriptor, valueDescriptor) {
    this.ll_1 = serialName;
    this.ml_1 = keyDescriptor;
    this.nl_1 = valueDescriptor;
    this.ol_1 = 2;
  }
  protoOf(MapLikeDescriptor).xg = function () {
    return this.ll_1;
  };
  protoOf(MapLikeDescriptor).yg = function () {
    return StructureKind$MAP$getInstance();
  };
  protoOf(MapLikeDescriptor).ah = function () {
    return this.ol_1;
  };
  protoOf(MapLikeDescriptor).ch = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return index.toString();
  };
  protoOf(MapLikeDescriptor).dh = function (name) {
    var tmp0_safe_receiver = toIntOrNull(name);
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.takeIf' call
      var tmp_0;
      if (tmp0_safe_receiver >= 0) {
        tmp_0 = tmp0_safe_receiver;
      } else {
        tmp_0 = null;
      }
      tmp = tmp_0;
    }
    var tmp1_elvis_lhs = tmp;
    return tmp1_elvis_lhs == null ? -3 : tmp1_elvis_lhs;
  };
  protoOf(MapLikeDescriptor).gh = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return false;
  };
  protoOf(MapLikeDescriptor).eh = function (index) {
    requireNonNegativeIndex(index, this.xg());
    return emptyList();
  };
  protoOf(MapLikeDescriptor).fh = function (index) {
    requireNonNegativeIndex(index, this.xg());
    switch (index % 2 | 0) {
      case 0:
        var tmp = this.ml_1;
        break;
      case 1:
        tmp = this.nl_1;
        break;
      default:
        // Inline function 'kotlin.error' call

        var message = 'Unreached';
        throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
    }
    return tmp;
  };
  protoOf(MapLikeDescriptor).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof MapLikeDescriptor))
      return false;
    if (!(this.xg() === other.xg()))
      return false;
    if (!equals(this.ml_1, other.ml_1))
      return false;
    if (!equals(this.nl_1, other.nl_1))
      return false;
    return true;
  };
  protoOf(MapLikeDescriptor).hashCode = function () {
    var result = getStringHashCode(this.xg());
    result = imul(31, result) + hashCode(this.ml_1) | 0;
    result = imul(31, result) + hashCode(this.nl_1) | 0;
    return result;
  };
  protoOf(MapLikeDescriptor).toString = function () {
    return this.xg() + '(' + toString(this.ml_1) + ', ' + toString(this.nl_1) + ')';
  };
  function requireNonNegativeIndex(index, name) {
    if (index < 0)
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$('Illegal index ' + index + ', ' + name + ' expects only non-negative indices');
  }
  function PrimitiveArrayDescriptor(primitive) {
    ListLikeDescriptor.call(this, primitive);
    this.tl_1 = primitive.xg() + 'Array';
  }
  protoOf(PrimitiveArrayDescriptor).xg = function () {
    return this.tl_1;
  };
  function ArrayListSerializer(element) {
    CollectionSerializer.call(this, element);
    this.vl_1 = new ArrayListClassDesc(element.sf());
  }
  protoOf(ArrayListSerializer).sf = function () {
    return this.vl_1;
  };
  protoOf(ArrayListSerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1) {
      // Inline function 'kotlin.collections.arrayListOf' call
      return ArrayList$ArrayList_init_$Create$_0();
    }
    return ArrayList$ArrayList_init_$Create$(initialCapacityHint);
  };
  protoOf(ArrayListSerializer).xl = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(ArrayListSerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.xl(tmp instanceof ArrayList ? tmp : THROW_CCE());
  };
  protoOf(ArrayListSerializer).zl = function (_this__u8e3s4) {
    return _this__u8e3s4;
  };
  protoOf(ArrayListSerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.zl(tmp instanceof ArrayList ? tmp : THROW_CCE());
  };
  protoOf(ArrayListSerializer).bm = function (_this__u8e3s4, expectedSize) {
    if (_this__u8e3s4 instanceof ArrayList) {
      // Inline function 'kotlin.also' call
      _this__u8e3s4.m4(expectedSize);
      return _this__u8e3s4;
    }
    if (expectedSize === _this__u8e3s4.z())
      return ArrayList$ArrayList_init_$Create$_1(_this__u8e3s4);
    // Inline function 'kotlin.also' call
    var this_0 = ArrayList$ArrayList_init_$Create$(expectedSize);
    this_0.e1(_this__u8e3s4);
    return this_0;
  };
  protoOf(ArrayListSerializer).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.bm(isInterface(tmp, KtList) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(ArrayListSerializer).dm = function (_this__u8e3s4, index, element) {
    _this__u8e3s4.t3(index, element);
  };
  protoOf(ArrayListSerializer).em = function (_this__u8e3s4, index, element) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.dm(tmp instanceof ArrayList ? tmp : THROW_CCE(), index, element);
  };
  function HashSetSerializer(eSerializer) {
    CollectionSerializer.call(this, eSerializer);
    this.pm_1 = new HashSetClassDesc(eSerializer.sf());
  }
  protoOf(HashSetSerializer).sf = function () {
    return this.pm_1;
  };
  protoOf(HashSetSerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1)
      return HashSet$HashSet_init_$Create$();
    return newHashSet(initialCapacityHint);
  };
  protoOf(HashSetSerializer).qm = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(HashSetSerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.qm(tmp instanceof HashSet ? tmp : THROW_CCE());
  };
  protoOf(HashSetSerializer).rm = function (_this__u8e3s4) {
    return _this__u8e3s4;
  };
  protoOf(HashSetSerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.rm(tmp instanceof HashSet ? tmp : THROW_CCE());
  };
  protoOf(HashSetSerializer).sm = function (_this__u8e3s4, expectedSize) {
    if (_this__u8e3s4 instanceof HashSet)
      return _this__u8e3s4;
    if (expectedSize <= _this__u8e3s4.z())
      return HashSet$HashSet_init_$Create$_0(_this__u8e3s4);
    // Inline function 'kotlin.also' call
    var this_0 = newHashSet(expectedSize);
    this_0.e1(_this__u8e3s4);
    return this_0;
  };
  protoOf(HashSetSerializer).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.sm(isInterface(tmp, KtSet) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(HashSetSerializer).tm = function (_this__u8e3s4, index, element) {
    _this__u8e3s4.y(element);
  };
  protoOf(HashSetSerializer).em = function (_this__u8e3s4, index, element) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.tm(tmp instanceof HashSet ? tmp : THROW_CCE(), index, element);
  };
  function LinkedHashSetSerializer(eSerializer) {
    CollectionSerializer.call(this, eSerializer);
    this.vm_1 = new LinkedHashSetClassDesc(eSerializer.sf());
  }
  protoOf(LinkedHashSetSerializer).sf = function () {
    return this.vm_1;
  };
  protoOf(LinkedHashSetSerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1) {
      // Inline function 'kotlin.collections.linkedSetOf' call
      return LinkedHashSet$LinkedHashSet_init_$Create$();
    }
    return newLinkedHashSet(initialCapacityHint);
  };
  protoOf(LinkedHashSetSerializer).wm = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(LinkedHashSetSerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.wm(tmp instanceof LinkedHashSet ? tmp : THROW_CCE());
  };
  protoOf(LinkedHashSetSerializer).xm = function (_this__u8e3s4) {
    return _this__u8e3s4;
  };
  protoOf(LinkedHashSetSerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.xm(tmp instanceof LinkedHashSet ? tmp : THROW_CCE());
  };
  protoOf(LinkedHashSetSerializer).sm = function (_this__u8e3s4, expectedSize) {
    if (_this__u8e3s4 instanceof LinkedHashSet)
      return _this__u8e3s4;
    if (expectedSize <= _this__u8e3s4.z())
      return LinkedHashSet$LinkedHashSet_init_$Create$_0(_this__u8e3s4);
    // Inline function 'kotlin.also' call
    var this_0 = newLinkedHashSet(expectedSize);
    this_0.e1(_this__u8e3s4);
    return this_0;
  };
  protoOf(LinkedHashSetSerializer).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.sm(isInterface(tmp, KtSet) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(LinkedHashSetSerializer).ym = function (_this__u8e3s4, index, element) {
    _this__u8e3s4.y(element);
  };
  protoOf(LinkedHashSetSerializer).em = function (_this__u8e3s4, index, element) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ym(tmp instanceof LinkedHashSet ? tmp : THROW_CCE(), index, element);
  };
  function HashMapSerializer(kSerializer, vSerializer) {
    MapLikeSerializer.call(this, kSerializer, vSerializer);
    this.bn_1 = new HashMapClassDesc(kSerializer.sf(), vSerializer.sf());
  }
  protoOf(HashMapSerializer).sf = function () {
    return this.bn_1;
  };
  protoOf(HashMapSerializer).cn = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(HashMapSerializer).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.cn(isInterface(tmp, KtMap) ? tmp : THROW_CCE());
  };
  protoOf(HashMapSerializer).en = function (_this__u8e3s4) {
    // Inline function 'kotlin.collections.iterator' call
    return _this__u8e3s4.g2().t();
  };
  protoOf(HashMapSerializer).fn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.en(isInterface(tmp, KtMap) ? tmp : THROW_CCE());
  };
  protoOf(HashMapSerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1)
      return HashMap$HashMap_init_$Create$();
    return newHashMap(initialCapacityHint);
  };
  protoOf(HashMapSerializer).gn = function (_this__u8e3s4) {
    return imul(_this__u8e3s4.z(), 2);
  };
  protoOf(HashMapSerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.gn(tmp instanceof HashMap ? tmp : THROW_CCE());
  };
  protoOf(HashMapSerializer).hn = function (_this__u8e3s4) {
    return _this__u8e3s4;
  };
  protoOf(HashMapSerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.hn(tmp instanceof HashMap ? tmp : THROW_CCE());
  };
  protoOf(HashMapSerializer).in = function (_this__u8e3s4, expectedSize) {
    if (_this__u8e3s4 instanceof HashMap)
      return _this__u8e3s4;
    if (expectedSize <= _this__u8e3s4.z())
      return HashMap$HashMap_init_$Create$_0(_this__u8e3s4);
    // Inline function 'kotlin.also' call
    var this_0 = newHashMap(expectedSize);
    this_0.k2(_this__u8e3s4);
    return this_0;
  };
  protoOf(HashMapSerializer).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.in(isInterface(tmp, KtMap) ? tmp : THROW_CCE(), expectedSize);
  };
  function LinkedHashMapSerializer(kSerializer, vSerializer) {
    MapLikeSerializer.call(this, kSerializer, vSerializer);
    this.pn_1 = new LinkedHashMapClassDesc(kSerializer.sf(), vSerializer.sf());
  }
  protoOf(LinkedHashMapSerializer).sf = function () {
    return this.pn_1;
  };
  protoOf(LinkedHashMapSerializer).cn = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(LinkedHashMapSerializer).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.cn(isInterface(tmp, KtMap) ? tmp : THROW_CCE());
  };
  protoOf(LinkedHashMapSerializer).en = function (_this__u8e3s4) {
    // Inline function 'kotlin.collections.iterator' call
    return _this__u8e3s4.g2().t();
  };
  protoOf(LinkedHashMapSerializer).fn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.en(isInterface(tmp, KtMap) ? tmp : THROW_CCE());
  };
  protoOf(LinkedHashMapSerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1)
      return LinkedHashMap$LinkedHashMap_init_$Create$();
    return newLinkedHashMap(initialCapacityHint);
  };
  protoOf(LinkedHashMapSerializer).qn = function (_this__u8e3s4) {
    return imul(_this__u8e3s4.z(), 2);
  };
  protoOf(LinkedHashMapSerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.qn(tmp instanceof LinkedHashMap ? tmp : THROW_CCE());
  };
  protoOf(LinkedHashMapSerializer).rn = function (_this__u8e3s4) {
    return _this__u8e3s4;
  };
  protoOf(LinkedHashMapSerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.rn(tmp instanceof LinkedHashMap ? tmp : THROW_CCE());
  };
  protoOf(LinkedHashMapSerializer).in = function (_this__u8e3s4, expectedSize) {
    if (_this__u8e3s4 instanceof LinkedHashMap)
      return _this__u8e3s4;
    if (expectedSize <= _this__u8e3s4.z())
      return LinkedHashMap$LinkedHashMap_init_$Create$_0(_this__u8e3s4);
    // Inline function 'kotlin.also' call
    var this_0 = newLinkedHashMap(expectedSize);
    this_0.k2(_this__u8e3s4);
    return this_0;
  };
  protoOf(LinkedHashMapSerializer).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.in(isInterface(tmp, KtMap) ? tmp : THROW_CCE(), expectedSize);
  };
  function ReferenceArraySerializer(kClass, eSerializer) {
    CollectionLikeSerializer.call(this, eSerializer);
    this.tn_1 = kClass;
    this.un_1 = new ArrayClassDesc(eSerializer.sf());
  }
  protoOf(ReferenceArraySerializer).sf = function () {
    return this.un_1;
  };
  protoOf(ReferenceArraySerializer).vn = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(ReferenceArraySerializer).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.vn(isArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(ReferenceArraySerializer).wn = function (_this__u8e3s4) {
    return arrayIterator(_this__u8e3s4);
  };
  protoOf(ReferenceArraySerializer).fn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.wn(isArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(ReferenceArraySerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1) {
      // Inline function 'kotlin.collections.arrayListOf' call
      return ArrayList$ArrayList_init_$Create$_0();
    }
    return ArrayList$ArrayList_init_$Create$(initialCapacityHint);
  };
  protoOf(ReferenceArraySerializer).xn = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(ReferenceArraySerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.xn(tmp instanceof ArrayList ? tmp : THROW_CCE());
  };
  protoOf(ReferenceArraySerializer).yn = function (_this__u8e3s4) {
    return toNativeArrayImpl(_this__u8e3s4, this.tn_1);
  };
  protoOf(ReferenceArraySerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.yn(tmp instanceof ArrayList ? tmp : THROW_CCE());
  };
  protoOf(ReferenceArraySerializer).zn = function (_this__u8e3s4, expectedSize) {
    var expectedCapacity = coerceAtLeast(expectedSize, 0);
    // Inline function 'kotlin.also' call
    var this_0 = ArrayList$ArrayList_init_$Create$(expectedCapacity);
    addAll(this_0, _this__u8e3s4);
    return this_0;
  };
  protoOf(ReferenceArraySerializer).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.zn(isArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(ReferenceArraySerializer).ao = function (_this__u8e3s4, index, element) {
    _this__u8e3s4.t3(index, element);
  };
  protoOf(ReferenceArraySerializer).em = function (_this__u8e3s4, index, element) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ao(tmp instanceof ArrayList ? tmp : THROW_CCE(), index, element);
  };
  function CollectionSerializer(element) {
    CollectionLikeSerializer.call(this, element);
  }
  protoOf(CollectionSerializer).gm = function (_this__u8e3s4) {
    return _this__u8e3s4.z();
  };
  protoOf(CollectionSerializer).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.gm(isInterface(tmp, Collection) ? tmp : THROW_CCE());
  };
  protoOf(CollectionSerializer).hm = function (_this__u8e3s4) {
    return _this__u8e3s4.t();
  };
  protoOf(CollectionSerializer).fn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.hm(isInterface(tmp, Collection) ? tmp : THROW_CCE());
  };
  function newHashSet(expectedCapacity) {
    var capacity = estimateCapacityForHashMap(expectedCapacity);
    return HashSet$HashSet_init_$Create$_1(capacity);
  }
  function newLinkedHashSet(expectedCapacity) {
    var capacity = estimateCapacityForHashMap(expectedCapacity);
    return LinkedHashSet$LinkedHashSet_init_$Create$_1(capacity);
  }
  function MapLikeSerializer(keySerializer, valueSerializer) {
    AbstractCollectionSerializer.call(this);
    this.jn_1 = keySerializer;
    this.kn_1 = valueSerializer;
  }
  protoOf(MapLikeSerializer).ln = function (decoder, builder, startIndex, size) {
    // Inline function 'kotlin.require' call
    if (!(size >= 0)) {
      var message = 'Size must be known in advance when using READ_ALL';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    var progression = step(until(0, imul(size, 2)), 2);
    var inductionVariable = progression.h1_1;
    var last = progression.i1_1;
    var step_0 = progression.j1_1;
    if (step_0 > 0 && inductionVariable <= last || (step_0 < 0 && last <= inductionVariable))
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + step_0 | 0;
        this.mn(decoder, startIndex + index | 0, builder, false);
      }
       while (!(index === last));
  };
  protoOf(MapLikeSerializer).km = function (decoder, builder, startIndex, size) {
    var tmp = ensureNotNull(builder);
    return this.ln(decoder, isInterface(tmp, KtMutableMap) ? tmp : THROW_CCE(), startIndex, size);
  };
  protoOf(MapLikeSerializer).mn = function (decoder, index, builder, checkIndex) {
    var key = decoder.hj(this.sf(), index, this.jn_1);
    var tmp;
    if (checkIndex) {
      // Inline function 'kotlin.also' call
      var this_0 = decoder.lj(this.sf());
      // Inline function 'kotlin.require' call
      if (!(this_0 === (index + 1 | 0))) {
        var message = 'Value must follow key in a map, index for key: ' + index + ', returned index for value: ' + this_0;
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
      }
      tmp = this_0;
    } else {
      tmp = index + 1 | 0;
    }
    var vIndex = tmp;
    var tmp_0;
    var tmp_1;
    if (builder.b2(key)) {
      tmp_1 = !(this.kn_1.sf().yg() instanceof PrimitiveKind);
    } else {
      tmp_1 = false;
    }
    if (tmp_1) {
      tmp_0 = decoder.gj(this.sf(), vIndex, this.kn_1, getValue(builder, key));
    } else {
      tmp_0 = decoder.hj(this.sf(), vIndex, this.kn_1);
    }
    var value = tmp_0;
    // Inline function 'kotlin.collections.set' call
    builder.j2(key, value);
  };
  protoOf(MapLikeSerializer).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.mn(decoder, index, isInterface(tmp, KtMutableMap) ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(MapLikeSerializer).jm = function (encoder, value) {
    var size = this.dn(value);
    // Inline function 'kotlinx.serialization.encoding.encodeCollection' call
    var descriptor = this.sf();
    var composite = encoder.qk(descriptor, size);
    var iterator = this.fn(value);
    var index = 0;
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s = iterator;
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      // Inline function 'kotlin.collections.component1' call
      var k = element.z1();
      // Inline function 'kotlin.collections.component2' call
      var v = element.a2();
      var tmp = this.sf();
      var _unary__edvuaz = index;
      index = _unary__edvuaz + 1 | 0;
      composite.lk(tmp, _unary__edvuaz, this.jn_1, k);
      var tmp_0 = this.sf();
      var _unary__edvuaz_0 = index;
      index = _unary__edvuaz_0 + 1 | 0;
      composite.lk(tmp_0, _unary__edvuaz_0, this.kn_1, v);
    }
    composite.vi(descriptor);
  };
  protoOf(MapLikeSerializer).tf = function (encoder, value) {
    return this.jm(encoder, value);
  };
  function newHashMap(expectedCapacity) {
    var capacity = estimateCapacityForHashMap(expectedCapacity);
    return HashMap$HashMap_init_$Create$_1(capacity);
  }
  function newLinkedHashMap(expectedCapacity) {
    var capacity = estimateCapacityForHashMap(expectedCapacity);
    return LinkedHashMap$LinkedHashMap_init_$Create$_1(capacity);
  }
  function CollectionLikeSerializer(elementSerializer) {
    AbstractCollectionSerializer.call(this);
    this.im_1 = elementSerializer;
  }
  protoOf(CollectionLikeSerializer).jm = function (encoder, value) {
    var size = this.dn(value);
    // Inline function 'kotlinx.serialization.encoding.encodeCollection' call
    var descriptor = this.sf();
    var composite = encoder.qk(descriptor, size);
    var iterator = this.fn(value);
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        composite.lk(this.sf(), index, this.im_1, iterator.v());
      }
       while (inductionVariable < size);
    composite.vi(descriptor);
  };
  protoOf(CollectionLikeSerializer).tf = function (encoder, value) {
    return this.jm(encoder, value);
  };
  protoOf(CollectionLikeSerializer).km = function (decoder, builder, startIndex, size) {
    // Inline function 'kotlin.require' call
    if (!(size >= 0)) {
      var message = 'Size must be known in advance when using READ_ALL';
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var index = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        this.lm(decoder, startIndex + index | 0, builder, false);
      }
       while (inductionVariable < size);
  };
  protoOf(CollectionLikeSerializer).lm = function (decoder, index, builder, checkIndex) {
    this.em(builder, index, decoder.hj(this.sf(), index, this.im_1));
  };
  function AbstractCollectionSerializer() {
  }
  protoOf(AbstractCollectionSerializer).nm = function (decoder, previous) {
    var compositeDecoder = decoder.ui(this.sf());
    var expectedSize = compositeDecoder.mj(this.sf());
    // Inline function 'kotlin.require' call
    if (!(expectedSize >= -1)) {
      var message = 'Decoded collection size should be either non-negative, or -1 (meaning, unknown). Was: ' + expectedSize;
      throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
    }
    var tmp;
    if (!(previous == null)) {
      tmp = this.cm(previous, this.dn(previous) + coerceAtLeast(expectedSize, 0) | 0);
    } else {
      tmp = this.wl(expectedSize);
    }
    var builder = tmp;
    var startIndex = this.yl(builder);
    if (compositeDecoder.kj()) {
      this.km(compositeDecoder, builder, startIndex, expectedSize);
    } else {
      $l$loop: while (true) {
        var index = compositeDecoder.lj(this.sf());
        if (index === -1)
          break $l$loop;
        this.mm(compositeDecoder, startIndex + index | 0, builder);
      }
    }
    compositeDecoder.vi(this.sf());
    return this.am(builder);
  };
  protoOf(AbstractCollectionSerializer).uf = function (decoder) {
    return this.nm(decoder, null);
  };
  protoOf(AbstractCollectionSerializer).mm = function (decoder, index, builder, checkIndex, $super) {
    checkIndex = checkIndex === VOID ? true : checkIndex;
    var tmp;
    if ($super === VOID) {
      this.lm(decoder, index, builder, checkIndex);
      tmp = Unit$instance;
    } else {
      tmp = $super.lm.call(this, decoder, index, builder, checkIndex);
    }
    return tmp;
  };
  function PrimitiveArraySerializer(primitiveSerializer) {
    CollectionLikeSerializer.call(this, primitiveSerializer);
    this.co_1 = new PrimitiveArrayDescriptor(primitiveSerializer.sf());
  }
  protoOf(PrimitiveArraySerializer).sf = function () {
    return this.co_1;
  };
  protoOf(PrimitiveArraySerializer).do = function (_this__u8e3s4) {
    return _this__u8e3s4.eo();
  };
  protoOf(PrimitiveArraySerializer).yl = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.do(tmp instanceof PrimitiveArrayBuilder ? tmp : THROW_CCE());
  };
  protoOf(PrimitiveArraySerializer).fo = function (_this__u8e3s4) {
    return _this__u8e3s4.go();
  };
  protoOf(PrimitiveArraySerializer).am = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.fo(tmp instanceof PrimitiveArrayBuilder ? tmp : THROW_CCE());
  };
  protoOf(PrimitiveArraySerializer).ho = function (_this__u8e3s4) {
    // Inline function 'kotlin.error' call
    var message = 'This method lead to boxing and must not be used, use writeContents instead';
    throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
  };
  protoOf(PrimitiveArraySerializer).fn = function (_this__u8e3s4) {
    return this.ho(_this__u8e3s4);
  };
  protoOf(PrimitiveArraySerializer).io = function (_this__u8e3s4, index, element) {
    // Inline function 'kotlin.error' call
    var message = 'This method lead to boxing and must not be used, use Builder.append instead';
    throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
  };
  protoOf(PrimitiveArraySerializer).em = function (_this__u8e3s4, index, element) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.io(tmp instanceof PrimitiveArrayBuilder ? tmp : THROW_CCE(), index, element);
  };
  protoOf(PrimitiveArraySerializer).wl = function (initialCapacityHint) {
    if (initialCapacityHint === -1)
      return this.jo();
    return this.ko(initialCapacityHint);
  };
  protoOf(PrimitiveArraySerializer).no = function (encoder, value) {
    var size = this.dn(value);
    // Inline function 'kotlinx.serialization.encoding.encodeCollection' call
    var descriptor = this.co_1;
    var composite = encoder.qk(descriptor, size);
    this.mo(composite, value, size);
    composite.vi(descriptor);
  };
  protoOf(PrimitiveArraySerializer).tf = function (encoder, value) {
    return this.no(encoder, value);
  };
  protoOf(PrimitiveArraySerializer).jm = function (encoder, value) {
    return this.no(encoder, value);
  };
  protoOf(PrimitiveArraySerializer).uf = function (decoder) {
    return this.nm(decoder, null);
  };
  function PrimitiveArrayBuilder() {
  }
  protoOf(PrimitiveArrayBuilder).po = function (requiredCapacity, $super) {
    requiredCapacity = requiredCapacity === VOID ? this.eo() + 1 | 0 : requiredCapacity;
    var tmp;
    if ($super === VOID) {
      this.oo(requiredCapacity);
      tmp = Unit$instance;
    } else {
      tmp = $super.oo.call(this, requiredCapacity);
    }
    return tmp;
  };
  var ElementMarker$Companion$instance;
  function ElementMarker$Companion$getInstance() {
    ElementMarker$static_init();
    return ElementMarker$Companion$instance;
  }
  var ElementMarker$static_init_state;
  function ElementMarker$static_init() {
    var state = ElementMarker$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(ElementMarker);
    }
    ElementMarker$static_init_state = 0;
    try {
      if (ElementMarker$Companion$instance == null)
        new ElementMarker$Companion();
    } catch ($p) {
      var reason = $p;
      ElementMarker$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function ElementMarker$Companion() {
    ElementMarker$Companion$instance = this;
    this.qo_1 = longArray(0);
  }
  function ElementMarker$prepareHighMarksArray($this, elementsCount) {
    var slotsCount = (elementsCount - 1 | 0) >>> 6 | 0;
    var elementsInLastSlot = elementsCount & 63;
    var highMarks = longArray(slotsCount);
    if (!(elementsInLastSlot === 0)) {
      highMarks[get_lastIndex(highMarks)] = shiftLeft(new Long(-1, -1), elementsCount);
    }
    return highMarks;
  }
  function ElementMarker$markHigh($this, index) {
    var slot = (index >>> 6 | 0) - 1 | 0;
    var offsetInSlot = index & 63;
    $this.uo_1[slot] = bitwiseOr($this.uo_1[slot], shiftLeft(new Long(1, 0), offsetInSlot));
  }
  function ElementMarker$nextUnmarkedHighIndex($this) {
    var inductionVariable = 0;
    var last = $this.uo_1.length - 1 | 0;
    if (inductionVariable <= last)
      do {
        var slot = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var slotOffset = imul(slot + 1 | 0, 64);
        var slotMarks = $this.uo_1[slot];
        while (!equalsLong(slotMarks, new Long(-1, -1))) {
          var indexInSlot = countTrailingZeroBits(invert(slotMarks));
          slotMarks = bitwiseOr(slotMarks, shiftLeft(new Long(1, 0), indexInSlot));
          var index = slotOffset + indexInSlot | 0;
          if ($this.so_1($this.ro_1, index)) {
            $this.uo_1[slot] = slotMarks;
            return index;
          }
        }
        $this.uo_1[slot] = slotMarks;
      }
       while (inductionVariable <= last);
    return -1;
  }
  function ElementMarker(descriptor, readIfAbsent) {
    ElementMarker$Companion$getInstance();
    ElementMarker$static_init();
    this.ro_1 = descriptor;
    this.so_1 = readIfAbsent;
    var elementsCount = this.ro_1.ah();
    if (elementsCount <= 64) {
      var tmp;
      if (elementsCount === 64) {
        tmp = new Long(0, 0);
      } else {
        tmp = shiftLeft(new Long(-1, -1), elementsCount);
      }
      this.to_1 = tmp;
      this.uo_1 = ElementMarker$Companion$getInstance().qo_1;
    } else {
      this.to_1 = new Long(0, 0);
      this.uo_1 = ElementMarker$prepareHighMarksArray(this, elementsCount);
    }
  }
  protoOf(ElementMarker).vo = function (index) {
    if (index < 64) {
      this.to_1 = bitwiseOr(this.to_1, shiftLeft(new Long(1, 0), index));
    } else {
      ElementMarker$markHigh(this, index);
    }
  };
  protoOf(ElementMarker).wo = function () {
    var elementsCount = this.ro_1.ah();
    while (!equalsLong(this.to_1, new Long(-1, -1))) {
      var index = countTrailingZeroBits(invert(this.to_1));
      this.to_1 = bitwiseOr(this.to_1, shiftLeft(new Long(1, 0), index));
      if (this.so_1(this.ro_1, index)) {
        return index;
      }
    }
    if (elementsCount > 64) {
      return ElementMarker$nextUnmarkedHighIndex(this);
    }
    return -1;
  };
  function createSimpleEnumSerializer(serialName, values) {
    return new EnumSerializer(serialName, values);
  }
  function EnumSerializer$createUnmarkedDescriptor($this, serialName) {
    var d = new EnumDescriptor(serialName, $this.xo_1.length);
    // Inline function 'kotlin.collections.forEach' call
    var indexedObject = $this.xo_1;
    var inductionVariable = 0;
    var last = indexedObject.length;
    while (inductionVariable < last) {
      var element = indexedObject[inductionVariable];
      inductionVariable = inductionVariable + 1 | 0;
      d.mp(element.l2_1);
    }
    return d;
  }
  function EnumSerializer$EnumSerializer$descriptor$delegate$lambda(this$0, $serialName) {
    return function () {
      var tmp0_elvis_lhs = this$0.yo_1;
      return tmp0_elvis_lhs == null ? EnumSerializer$createUnmarkedDescriptor(this$0, $serialName) : tmp0_elvis_lhs;
    };
  }
  function EnumSerializer$EnumSerializer$_get_descriptor_$ref_fevh6z() {
    return constructCallableReference(function (p0) {
      return p0.sf();
    }, 1, 0, 2);
  }
  function EnumSerializer(serialName, values) {
    this.xo_1 = values;
    this.yo_1 = null;
    this.zo_1 = lazy_0(EnumSerializer$EnumSerializer$descriptor$delegate$lambda(this, serialName));
  }
  protoOf(EnumSerializer).sf = function () {
    var tmp0 = this.zo_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('descriptor', 1, tmp, EnumSerializer$EnumSerializer$_get_descriptor_$ref_fevh6z(), null);
    return tmp0.a2();
  };
  protoOf(EnumSerializer).np = function (encoder, value) {
    var index = indexOf(this.xo_1, value);
    if (index === -1) {
      throw SerializationException$SerializationException_init_$Create$_0(toString(value) + ' is not a valid enum ' + this.sf().xg() + ', ' + ('must be one of ' + contentToString(this.xo_1)));
    }
    encoder.zj(this.sf(), index);
  };
  protoOf(EnumSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.np(encoder, tmp instanceof Enum ? tmp : THROW_CCE());
  };
  protoOf(EnumSerializer).uf = function (decoder) {
    var index = decoder.qi(this.sf());
    if (!(0 <= index ? index <= (this.xo_1.length - 1 | 0) : false)) {
      throw SerializationException$SerializationException_init_$Create$_0('' + index + ' is not among valid ' + this.sf().xg() + ' enum values, ' + ('values size is ' + this.xo_1.length));
    }
    return this.xo_1[index];
  };
  protoOf(EnumSerializer).toString = function () {
    return 'kotlinx.serialization.internal.EnumSerializer<' + this.sf().xg() + '>';
  };
  function EnumDescriptor$_get_elementDescriptors__n9a689($this) {
    var tmp0 = $this.bq_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('elementDescriptors', 1, tmp, EnumDescriptor$EnumDescriptor$_get_elementDescriptors_$ref_e7ynua(), null);
    return tmp0.a2();
  }
  function EnumDescriptor$EnumDescriptor$elementDescriptors$delegate$lambda($elementsCount, $name, this$0) {
    return function () {
      var tmp = 0;
      var tmp_0 = $elementsCount;
      // Inline function 'kotlin.arrayOfNulls' call
      var tmp_1 = Array(tmp_0);
      while (tmp < tmp_0) {
        var tmp_2 = tmp;
        tmp_1[tmp_2] = buildSerialDescriptor($name + '.' + this$0.ch(tmp_2), StructureKind$OBJECT$getInstance(), []);
        tmp = tmp + 1 | 0;
      }
      return tmp_1;
    };
  }
  function EnumDescriptor$EnumDescriptor$_get_elementDescriptors_$ref_e7ynua() {
    return constructCallableReference(function (p0) {
      return EnumDescriptor$_get_elementDescriptors__n9a689(p0);
    }, 1, 0, 3);
  }
  function EnumDescriptor(name, elementsCount) {
    PluginGeneratedSerialDescriptor.call(this, name, VOID, elementsCount);
    this.aq_1 = SerialKind$ENUM$getInstance();
    this.bq_1 = lazy_0(EnumDescriptor$EnumDescriptor$elementDescriptors$delegate$lambda(elementsCount, name, this));
  }
  protoOf(EnumDescriptor).yg = function () {
    return this.aq_1;
  };
  protoOf(EnumDescriptor).fh = function (index) {
    return getChecked(EnumDescriptor$_get_elementDescriptors__n9a689(this), index);
  };
  protoOf(EnumDescriptor).equals = function (other) {
    if (this === other)
      return true;
    if (other == null)
      return false;
    if (!isInterface(other, SerialDescriptor))
      return false;
    if (!(other.yg() === SerialKind$ENUM$getInstance()))
      return false;
    if (!(this.xg() === other.xg()))
      return false;
    if (!equals(cachedSerialNames(this), cachedSerialNames(other)))
      return false;
    return true;
  };
  protoOf(EnumDescriptor).toString = function () {
    return joinToString(get_elementNames(this), ', ', this.xg() + '(', ')');
  };
  protoOf(EnumDescriptor).hashCode = function () {
    var result = getStringHashCode(this.xg());
    // Inline function 'kotlinx.serialization.internal.elementsHashCodeBy' call
    // Inline function 'kotlin.collections.fold' call
    var accumulator = 1;
    var _iterator__ex2g4s = get_elementNames(this).t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var hash = accumulator;
      // Inline function 'kotlin.hashCode' call
      var tmp1_elvis_lhs = element == null ? null : hashCode(element);
      accumulator = imul(31, hash) + (tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs) | 0;
    }
    var elementsHashCode = accumulator;
    result = imul(31, result) + elementsHashCode | 0;
    return result;
  };
  function InlinePrimitiveDescriptor(name, primitiveSerializer) {
    return new InlineClassDescriptor(name, new InlinePrimitiveDescriptor$1(primitiveSerializer));
  }
  function InlineClassDescriptor(name, generatedSerializer) {
    PluginGeneratedSerialDescriptor.call(this, name, generatedSerializer, 1);
    this.qq_1 = true;
  }
  protoOf(InlineClassDescriptor).zg = function () {
    return this.qq_1;
  };
  protoOf(InlineClassDescriptor).hashCode = function () {
    return imul(protoOf(PluginGeneratedSerialDescriptor).hashCode.call(this), 31);
  };
  protoOf(InlineClassDescriptor).equals = function (other) {
    var tmp$ret$0;
    $l$block_5: {
      // Inline function 'kotlinx.serialization.internal.equalsImpl' call
      if (this === other) {
        tmp$ret$0 = true;
        break $l$block_5;
      }
      if (!(other instanceof InlineClassDescriptor)) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(this.xg() === other.xg())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(other.qq_1 && contentEquals(this.cq(), other.cq()))) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(this.ah() === other.ah())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      var inductionVariable = 0;
      var last = this.ah();
      if (inductionVariable < last)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          if (!(this.fh(index).xg() === other.fh(index).xg())) {
            tmp$ret$0 = false;
            break $l$block_5;
          }
          if (!equals(this.fh(index).yg(), other.fh(index).yg())) {
            tmp$ret$0 = false;
            break $l$block_5;
          }
        }
         while (inductionVariable < last);
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  };
  function InlinePrimitiveDescriptor$1($primitiveSerializer) {
    this.rq_1 = $primitiveSerializer;
  }
  protoOf(InlinePrimitiveDescriptor$1).sq = function () {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    return [this.rq_1];
  };
  protoOf(InlinePrimitiveDescriptor$1).sf = function () {
    // Inline function 'kotlin.error' call
    var message = 'unsupported';
    throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
  };
  protoOf(InlinePrimitiveDescriptor$1).tf = function (encoder, value) {
    // Inline function 'kotlin.error' call
    var message = 'unsupported';
    throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
  };
  protoOf(InlinePrimitiveDescriptor$1).uf = function (decoder) {
    // Inline function 'kotlin.error' call
    var message = 'unsupported';
    throw IllegalStateException$IllegalStateException_init_$Create$(toString(message));
  };
  function missingFieldExceptionWithNewMessage(exception, message) {
    return exception.ng(message);
  }
  function jsonCachedSerialNames(_this__u8e3s4) {
    return cachedSerialNames(_this__u8e3s4);
  }
  var NoOpEncoder$instance;
  function NoOpEncoder$getInstance() {
    if (NoOpEncoder$instance == null)
      new NoOpEncoder();
    return NoOpEncoder$instance;
  }
  function NoOpEncoder() {
    NoOpEncoder$instance = this;
    AbstractEncoder.call(this);
    this.uq_1 = EmptySerializersModule_0();
  }
  protoOf(NoOpEncoder).jj = function () {
    return this.uq_1;
  };
  protoOf(NoOpEncoder).oj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).pj = function () {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).qj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).rj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).sj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).tj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).uj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).vj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).wj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).xj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).yj = function (value) {
    return Unit$instance;
  };
  protoOf(NoOpEncoder).zj = function (enumDescriptor, index) {
    return Unit$instance;
  };
  var NothingSerialDescriptor$instance;
  function NothingSerialDescriptor$getInstance() {
    if (NothingSerialDescriptor$instance == null)
      new NothingSerialDescriptor();
    return NothingSerialDescriptor$instance;
  }
  function NothingSerialDescriptor$error($this) {
    throw IllegalStateException$IllegalStateException_init_$Create$('Descriptor for type `kotlin.Nothing` does not have elements');
  }
  function NothingSerialDescriptor() {
    NothingSerialDescriptor$instance = this;
    this.vq_1 = StructureKind$OBJECT$getInstance();
    this.wq_1 = 'kotlin.Nothing';
  }
  protoOf(NothingSerialDescriptor).yg = function () {
    return this.vq_1;
  };
  protoOf(NothingSerialDescriptor).xg = function () {
    return this.wq_1;
  };
  protoOf(NothingSerialDescriptor).ah = function () {
    return 0;
  };
  protoOf(NothingSerialDescriptor).ch = function (index) {
    NothingSerialDescriptor$error(this);
  };
  protoOf(NothingSerialDescriptor).dh = function (name) {
    NothingSerialDescriptor$error(this);
  };
  protoOf(NothingSerialDescriptor).gh = function (index) {
    NothingSerialDescriptor$error(this);
  };
  protoOf(NothingSerialDescriptor).fh = function (index) {
    NothingSerialDescriptor$error(this);
  };
  protoOf(NothingSerialDescriptor).eh = function (index) {
    NothingSerialDescriptor$error(this);
  };
  protoOf(NothingSerialDescriptor).toString = function () {
    return 'NothingSerialDescriptor';
  };
  protoOf(NothingSerialDescriptor).equals = function (other) {
    return this === other;
  };
  protoOf(NothingSerialDescriptor).hashCode = function () {
    return getStringHashCode(this.wq_1) + imul(31, this.vq_1.hashCode()) | 0;
  };
  function NullableSerializer(serializer) {
    this.xq_1 = serializer;
    this.yq_1 = new SerialDescriptorForNullable(this.xq_1.sf());
  }
  protoOf(NullableSerializer).sf = function () {
    return this.yq_1;
  };
  protoOf(NullableSerializer).zq = function (encoder, value) {
    if (!(value == null)) {
      encoder.pk();
      encoder.mk(this.xq_1, value);
    } else {
      encoder.pj();
    }
  };
  protoOf(NullableSerializer).tf = function (encoder, value) {
    return this.zq(encoder, value);
  };
  protoOf(NullableSerializer).uf = function (decoder) {
    return decoder.fi() ? decoder.ti(this.xq_1) : decoder.gi();
  };
  protoOf(NullableSerializer).equals = function (other) {
    if (this === other)
      return true;
    if (other == null || !getKClassFromExpression(this).equals(getKClassFromExpression(other)))
      return false;
    if (!(other instanceof NullableSerializer))
      THROW_CCE();
    if (!equals(this.xq_1, other.xq_1))
      return false;
    return true;
  };
  protoOf(NullableSerializer).hashCode = function () {
    return hashCode(this.xq_1);
  };
  function SerialDescriptorForNullable(original) {
    this.hh_1 = original;
    this.ih_1 = this.hh_1.xg() + '?';
    this.jh_1 = cachedSerialNames(this.hh_1);
  }
  protoOf(SerialDescriptorForNullable).xg = function () {
    return this.ih_1;
  };
  protoOf(SerialDescriptorForNullable).di = function () {
    return this.jh_1;
  };
  protoOf(SerialDescriptorForNullable).tg = function () {
    return true;
  };
  protoOf(SerialDescriptorForNullable).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof SerialDescriptorForNullable))
      return false;
    if (!equals(this.hh_1, other.hh_1))
      return false;
    return true;
  };
  protoOf(SerialDescriptorForNullable).toString = function () {
    return toString(this.hh_1) + '?';
  };
  protoOf(SerialDescriptorForNullable).hashCode = function () {
    return imul(hashCode(this.hh_1), 31);
  };
  protoOf(SerialDescriptorForNullable).yg = function () {
    return this.hh_1.yg();
  };
  protoOf(SerialDescriptorForNullable).zg = function () {
    return this.hh_1.zg();
  };
  protoOf(SerialDescriptorForNullable).ah = function () {
    return this.hh_1.ah();
  };
  protoOf(SerialDescriptorForNullable).bh = function () {
    return this.hh_1.bh();
  };
  protoOf(SerialDescriptorForNullable).ch = function (index) {
    return this.hh_1.ch(index);
  };
  protoOf(SerialDescriptorForNullable).dh = function (name) {
    return this.hh_1.dh(name);
  };
  protoOf(SerialDescriptorForNullable).eh = function (index) {
    return this.hh_1.eh(index);
  };
  protoOf(SerialDescriptorForNullable).fh = function (index) {
    return this.hh_1.fh(index);
  };
  protoOf(SerialDescriptorForNullable).gh = function (index) {
    return this.hh_1.gh(index);
  };
  function ObjectSerializer$ObjectSerializer$descriptor$delegate$lambda$lambda(this$0) {
    return function ($this$buildSerialDescriptor) {
      $this$buildSerialDescriptor.xf_1 = this$0.br_1;
      return Unit$instance;
    };
  }
  function ObjectSerializer$ObjectSerializer$descriptor$delegate$lambda($serialName, this$0) {
    return function () {
      var tmp = StructureKind$OBJECT$getInstance();
      return buildSerialDescriptor($serialName, tmp, [], ObjectSerializer$ObjectSerializer$descriptor$delegate$lambda$lambda(this$0));
    };
  }
  function ObjectSerializer$ObjectSerializer$_get_descriptor_$ref_cec957() {
    return constructCallableReference(function (p0) {
      return p0.sf();
    }, 1, 0, 4);
  }
  function ObjectSerializer(serialName, objectInstance) {
    this.ar_1 = objectInstance;
    this.br_1 = emptyList();
    var tmp = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.cr_1 = lazy(tmp, ObjectSerializer$ObjectSerializer$descriptor$delegate$lambda(serialName, this));
  }
  protoOf(ObjectSerializer).sf = function () {
    var tmp0 = this.cr_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('descriptor', 1, tmp, ObjectSerializer$ObjectSerializer$_get_descriptor_$ref_cec957(), null);
    return tmp0.a2();
  };
  protoOf(ObjectSerializer).ig = function (encoder, value) {
    encoder.ui(this.sf()).vi(this.sf());
  };
  protoOf(ObjectSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.ig(encoder, tmp);
  };
  protoOf(ObjectSerializer).uf = function (decoder) {
    // Inline function 'kotlinx.serialization.encoding.decodeStructure' call
    var descriptor = this.sf();
    var composite = decoder.ui(descriptor);
    var tmp$ret$1;
    $l$block_0: {
      if (composite.kj()) {
        tmp$ret$1 = Unit$instance;
        break $l$block_0;
      }
      var index = composite.lj(this.sf());
      if (index === -1) {
        tmp$ret$1 = Unit$instance;
        break $l$block_0;
      } else
        throw SerializationException$SerializationException_init_$Create$_0('Unexpected index ' + index);
    }
    var result = tmp$ret$1;
    composite.vi(descriptor);
    return this.ar_1;
  };
  function get_EMPTY_DESCRIPTOR_ARRAY() {
    _init_properties_Platform_common_kt__3qzecs();
    return EMPTY_DESCRIPTOR_ARRAY;
  }
  var EMPTY_DESCRIPTOR_ARRAY;
  function cachedSerialNames(_this__u8e3s4) {
    _init_properties_Platform_common_kt__3qzecs();
    if (isInterface(_this__u8e3s4, CachedNames))
      return _this__u8e3s4.di();
    var result = HashSet$HashSet_init_$Create$_1(_this__u8e3s4.ah());
    var inductionVariable = 0;
    var last = _this__u8e3s4.ah();
    if (inductionVariable < last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.collections.plusAssign' call
        var element = _this__u8e3s4.ch(i);
        result.y(element);
      }
       while (inductionVariable < last);
    return result;
  }
  function compactArray(_this__u8e3s4) {
    _init_properties_Platform_common_kt__3qzecs();
    // Inline function 'kotlin.takeUnless' call
    var tmp;
    // Inline function 'kotlin.collections.isNullOrEmpty' call
    if (!(_this__u8e3s4 == null || _this__u8e3s4.r())) {
      tmp = _this__u8e3s4;
    } else {
      tmp = null;
    }
    var tmp0_safe_receiver = tmp;
    var tmp_0;
    if (tmp0_safe_receiver == null) {
      tmp_0 = null;
    } else {
      // Inline function 'kotlin.collections.toTypedArray' call
      tmp_0 = copyToArray(tmp0_safe_receiver);
    }
    var tmp1_elvis_lhs = tmp_0;
    return tmp1_elvis_lhs == null ? get_EMPTY_DESCRIPTOR_ARRAY() : tmp1_elvis_lhs;
  }
  function kclass(_this__u8e3s4) {
    _init_properties_Platform_common_kt__3qzecs();
    var t = _this__u8e3s4.j();
    var tmp;
    if (!(t == null) && isInterface(t, KClass)) {
      tmp = t;
    } else {
      if (!(t == null) && isInterface(t, KTypeParameter)) {
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$('Captured type parameter ' + toString(t) + ' from generic non-reified function. ' + ('Such functionality cannot be supported because ' + toString(t) + ' is erased, either specify serializer explicitly or make ') + ('calling function inline with reified ' + toString(t) + '.'));
      } else {
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$('Only KClass supported as classifier, got ' + toString_0(t));
      }
    }
    var tmp_0 = tmp;
    return isInterface(tmp_0, KClass) ? tmp_0 : THROW_CCE();
  }
  function typeOrThrow(_this__u8e3s4) {
    _init_properties_Platform_common_kt__3qzecs();
    var tmp0 = _this__u8e3s4.er_1;
    var tmp$ret$0;
    $l$block: {
      // Inline function 'kotlin.requireNotNull' call
      if (tmp0 == null) {
        var message = 'Star projections in type arguments are not allowed, but had ' + toString_0(_this__u8e3s4.er_1);
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(toString(message));
      } else {
        tmp$ret$0 = tmp0;
        break $l$block;
      }
    }
    return tmp$ret$0;
  }
  function notRegisteredMessage(_this__u8e3s4) {
    _init_properties_Platform_common_kt__3qzecs();
    var tmp0_elvis_lhs = _this__u8e3s4.o();
    return notRegisteredMessage_0(tmp0_elvis_lhs == null ? '<local class name not available>' : tmp0_elvis_lhs);
  }
  function notRegisteredMessage_0(className) {
    _init_properties_Platform_common_kt__3qzecs();
    return "Serializer for class '" + className + "' is not found.\n" + "Please ensure that class is marked as '@Serializable' and that the serialization compiler plugin is applied.\n";
  }
  var properties_initialized_Platform_common_kt_i7q4ty;
  function _init_properties_Platform_common_kt__3qzecs() {
    var state = properties_initialized_Platform_common_kt_i7q4ty;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_Platform_common_kt_i7q4ty = 0;
    try {
      // Inline function 'kotlin.arrayOf' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      EMPTY_DESCRIPTOR_ARRAY = [];
    } catch ($p) {
      var reason = $p;
      properties_initialized_Platform_common_kt_i7q4ty = 2;
      staticInitializationFailure(reason);
    }
  }
  function throwMissingFieldException(seen, goldenMask, descriptor) {
    // Inline function 'kotlin.collections.mutableListOf' call
    var missingFields = ArrayList$ArrayList_init_$Create$_0();
    var missingFieldsBits = goldenMask & ~seen;
    var inductionVariable = 0;
    if (inductionVariable < 32)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        if (!((missingFieldsBits & 1) === 0)) {
          // Inline function 'kotlin.collections.plusAssign' call
          var element = descriptor.ch(i);
          missingFields.y(element);
        }
        missingFieldsBits = missingFieldsBits >>> 1 | 0;
      }
       while (inductionVariable < 32);
    throw MissingFieldException$MissingFieldException_init_$Create$(missingFields, descriptor.xg());
  }
  function PluginGeneratedSerialDescriptor$_get_childSerializers__8wfmej($this) {
    var tmp0 = $this.jp_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('childSerializers', 1, tmp, PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_get_childSerializers_$ref_m4ubb5(), null);
    return tmp0.a2();
  }
  function PluginGeneratedSerialDescriptor$_get__hashCode__tss0oe($this) {
    var tmp0 = $this.lp_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('_hashCode', 1, tmp, PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_get__hashCode_$ref_v4hu2k(), null);
    return tmp0.a2();
  }
  function PluginGeneratedSerialDescriptor$buildIndices($this) {
    var indices = HashMap$HashMap_init_$Create$();
    var inductionVariable = 0;
    var last = $this.ep_1.length - 1 | 0;
    if (inductionVariable <= last)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.collections.set' call
        var key = $this.ep_1[i];
        indices.j2(key, i);
      }
       while (inductionVariable <= last);
    return indices;
  }
  function PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$childSerializers$delegate$lambda(this$0) {
    return function () {
      var tmp0_safe_receiver = this$0.bp_1;
      var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.sq();
      return tmp1_elvis_lhs == null ? get_EMPTY_SERIALIZER_ARRAY() : tmp1_elvis_lhs;
    };
  }
  function PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_get_childSerializers_$ref_m4ubb5() {
    return constructCallableReference(function (p0) {
      return PluginGeneratedSerialDescriptor$_get_childSerializers__8wfmej(p0);
    }, 1, 0, 5);
  }
  function PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$typeParameterDescriptors$delegate$lambda(this$0) {
    return function () {
      var tmp0_safe_receiver = this$0.bp_1;
      var tmp1_safe_receiver = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.tq();
      var tmp;
      if (tmp1_safe_receiver == null) {
        tmp = null;
      } else {
        // Inline function 'kotlin.collections.map' call
        // Inline function 'kotlin.collections.mapTo' call
        var destination = ArrayList$ArrayList_init_$Create$(tmp1_safe_receiver.length);
        var inductionVariable = 0;
        var last = tmp1_safe_receiver.length;
        while (inductionVariable < last) {
          var item = tmp1_safe_receiver[inductionVariable];
          inductionVariable = inductionVariable + 1 | 0;
          var tmp$ret$2 = item.sf();
          destination.y(tmp$ret$2);
        }
        tmp = destination;
      }
      return compactArray(tmp);
    };
  }
  function PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_get_typeParameterDescriptors_$ref_ocgqmn() {
    return constructCallableReference(function (p0) {
      return p0.cq();
    }, 1, 0, 6);
  }
  function PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_hashCode$delegate$lambda(this$0) {
    return function () {
      return hashCodeImpl(this$0, this$0.cq());
    };
  }
  function PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_get__hashCode_$ref_v4hu2k() {
    return constructCallableReference(function (p0) {
      return PluginGeneratedSerialDescriptor$_get__hashCode__tss0oe(p0);
    }, 1, 0, 7);
  }
  function PluginGeneratedSerialDescriptor(serialName, generatedSerializer, elementsCount) {
    generatedSerializer = generatedSerializer === VOID ? null : generatedSerializer;
    this.ap_1 = serialName;
    this.bp_1 = generatedSerializer;
    this.cp_1 = elementsCount;
    this.dp_1 = -1;
    var tmp = 0;
    var tmp_0 = this.cp_1;
    // Inline function 'kotlin.arrayOfNulls' call
    var tmp_1 = Array(tmp_0);
    while (tmp < tmp_0) {
      tmp_1[tmp] = '[UNINITIALIZED]';
      tmp = tmp + 1 | 0;
    }
    this.ep_1 = tmp_1;
    // Inline function 'kotlin.arrayOfNulls' call
    var size = this.cp_1;
    this.fp_1 = Array(size);
    this.gp_1 = null;
    this.hp_1 = booleanArray(this.cp_1);
    this.ip_1 = emptyMap();
    var tmp_2 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.jp_1 = lazy(tmp_2, PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$childSerializers$delegate$lambda(this));
    var tmp_3 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.kp_1 = lazy(tmp_3, PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$typeParameterDescriptors$delegate$lambda(this));
    var tmp_4 = LazyThreadSafetyMode$PUBLICATION$getInstance();
    this.lp_1 = lazy(tmp_4, PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_hashCode$delegate$lambda(this));
  }
  protoOf(PluginGeneratedSerialDescriptor).xg = function () {
    return this.ap_1;
  };
  protoOf(PluginGeneratedSerialDescriptor).ah = function () {
    return this.cp_1;
  };
  protoOf(PluginGeneratedSerialDescriptor).yg = function () {
    return StructureKind$CLASS$getInstance();
  };
  protoOf(PluginGeneratedSerialDescriptor).bh = function () {
    var tmp0_elvis_lhs = this.gp_1;
    return tmp0_elvis_lhs == null ? emptyList() : tmp0_elvis_lhs;
  };
  protoOf(PluginGeneratedSerialDescriptor).di = function () {
    return this.ip_1.e2();
  };
  protoOf(PluginGeneratedSerialDescriptor).cq = function () {
    var tmp0 = this.kp_1;
    var tmp = KProperty1;
    // Inline function 'kotlin.getValue' call
    getPropertyCallableRef('typeParameterDescriptors', 1, tmp, PluginGeneratedSerialDescriptor$PluginGeneratedSerialDescriptor$_get_typeParameterDescriptors_$ref_ocgqmn(), null);
    return tmp0.a2();
  };
  protoOf(PluginGeneratedSerialDescriptor).dq = function (name, isOptional) {
    this.dp_1 = this.dp_1 + 1 | 0;
    this.ep_1[this.dp_1] = name;
    this.hp_1[this.dp_1] = isOptional;
    this.fp_1[this.dp_1] = null;
    if (this.dp_1 === (this.cp_1 - 1 | 0)) {
      this.ip_1 = PluginGeneratedSerialDescriptor$buildIndices(this);
    }
  };
  protoOf(PluginGeneratedSerialDescriptor).mp = function (name, isOptional, $super) {
    isOptional = isOptional === VOID ? false : isOptional;
    var tmp;
    if ($super === VOID) {
      this.dq(name, isOptional);
      tmp = Unit$instance;
    } else {
      tmp = $super.dq.call(this, name, isOptional);
    }
    return tmp;
  };
  protoOf(PluginGeneratedSerialDescriptor).fh = function (index) {
    return getChecked(PluginGeneratedSerialDescriptor$_get_childSerializers__8wfmej(this), index).sf();
  };
  protoOf(PluginGeneratedSerialDescriptor).gh = function (index) {
    return getChecked_0(this.hp_1, index);
  };
  protoOf(PluginGeneratedSerialDescriptor).eh = function (index) {
    var tmp0_elvis_lhs = getChecked(this.fp_1, index);
    return tmp0_elvis_lhs == null ? emptyList() : tmp0_elvis_lhs;
  };
  protoOf(PluginGeneratedSerialDescriptor).ch = function (index) {
    return getChecked(this.ep_1, index);
  };
  protoOf(PluginGeneratedSerialDescriptor).dh = function (name) {
    var tmp0_elvis_lhs = this.ip_1.d2(name);
    return tmp0_elvis_lhs == null ? -3 : tmp0_elvis_lhs;
  };
  protoOf(PluginGeneratedSerialDescriptor).equals = function (other) {
    var tmp$ret$0;
    $l$block_5: {
      // Inline function 'kotlinx.serialization.internal.equalsImpl' call
      if (this === other) {
        tmp$ret$0 = true;
        break $l$block_5;
      }
      if (!(other instanceof PluginGeneratedSerialDescriptor)) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(this.xg() === other.xg())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!contentEquals(this.cq(), other.cq())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      if (!(this.ah() === other.ah())) {
        tmp$ret$0 = false;
        break $l$block_5;
      }
      var inductionVariable = 0;
      var last = this.ah();
      if (inductionVariable < last)
        do {
          var index = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          if (!(this.fh(index).xg() === other.fh(index).xg())) {
            tmp$ret$0 = false;
            break $l$block_5;
          }
          if (!equals(this.fh(index).yg(), other.fh(index).yg())) {
            tmp$ret$0 = false;
            break $l$block_5;
          }
        }
         while (inductionVariable < last);
      tmp$ret$0 = true;
    }
    return tmp$ret$0;
  };
  protoOf(PluginGeneratedSerialDescriptor).hashCode = function () {
    return PluginGeneratedSerialDescriptor$_get__hashCode__tss0oe(this);
  };
  protoOf(PluginGeneratedSerialDescriptor).toString = function () {
    return toStringImpl(this);
  };
  function hashCodeImpl(_this__u8e3s4, typeParams) {
    var result = getStringHashCode(_this__u8e3s4.xg());
    result = imul(31, result) + contentHashCode(typeParams) | 0;
    var elementDescriptors = get_elementDescriptors(_this__u8e3s4);
    // Inline function 'kotlinx.serialization.internal.elementsHashCodeBy' call
    // Inline function 'kotlin.collections.fold' call
    var accumulator = 1;
    var _iterator__ex2g4s = elementDescriptors.t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      var hash = accumulator;
      var tmp = imul(31, hash);
      // Inline function 'kotlin.hashCode' call
      var tmp0_safe_receiver = element.xg();
      var tmp1_elvis_lhs = tmp0_safe_receiver == null ? null : hashCode(tmp0_safe_receiver);
      accumulator = tmp + (tmp1_elvis_lhs == null ? 0 : tmp1_elvis_lhs) | 0;
    }
    var namesHash = accumulator;
    // Inline function 'kotlinx.serialization.internal.elementsHashCodeBy' call
    // Inline function 'kotlin.collections.fold' call
    var accumulator_0 = 1;
    var _iterator__ex2g4s_0 = elementDescriptors.t();
    while (_iterator__ex2g4s_0.u()) {
      var element_0 = _iterator__ex2g4s_0.v();
      var hash_0 = accumulator_0;
      var tmp_0 = imul(31, hash_0);
      // Inline function 'kotlin.hashCode' call
      var tmp0_safe_receiver_0 = element_0.yg();
      var tmp1_elvis_lhs_0 = tmp0_safe_receiver_0 == null ? null : hashCode(tmp0_safe_receiver_0);
      accumulator_0 = tmp_0 + (tmp1_elvis_lhs_0 == null ? 0 : tmp1_elvis_lhs_0) | 0;
    }
    var kindHash = accumulator_0;
    result = imul(31, result) + namesHash | 0;
    result = imul(31, result) + kindHash | 0;
    return result;
  }
  function toStringImpl(_this__u8e3s4) {
    var tmp = until(0, _this__u8e3s4.ah());
    var tmp_0 = _this__u8e3s4.xg() + '(';
    return joinToString(tmp, ', ', tmp_0, ')', VOID, VOID, toStringImpl$lambda(_this__u8e3s4));
  }
  function toStringImpl$lambda($this_toStringImpl) {
    return function (i) {
      return $this_toStringImpl.ch(i) + ': ' + $this_toStringImpl.fh(i).xg();
    };
  }
  function get_EMPTY_SERIALIZER_ARRAY() {
    _init_properties_PluginHelperInterfaces_kt__xgvzfp();
    return EMPTY_SERIALIZER_ARRAY;
  }
  var EMPTY_SERIALIZER_ARRAY;
  function GeneratedSerializer() {
  }
  function SerializerFactory() {
  }
  var properties_initialized_PluginHelperInterfaces_kt_ap8in1;
  function _init_properties_PluginHelperInterfaces_kt__xgvzfp() {
    var state = properties_initialized_PluginHelperInterfaces_kt_ap8in1;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_PluginHelperInterfaces_kt_ap8in1 = 0;
    try {
      // Inline function 'kotlin.arrayOf' call
      // Inline function 'kotlin.js.unsafeCast' call
      // Inline function 'kotlin.js.asDynamic' call
      EMPTY_SERIALIZER_ARRAY = [];
    } catch ($p) {
      var reason = $p;
      properties_initialized_PluginHelperInterfaces_kt_ap8in1 = 2;
      staticInitializationFailure(reason);
    }
  }
  var CharArraySerializer$instance;
  function CharArraySerializer$getInstance() {
    if (CharArraySerializer$instance == null)
      new CharArraySerializer_0();
    return CharArraySerializer$instance;
  }
  function CharArraySerializer_0() {
    CharArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_9(Char$Companion$getInstance()));
  }
  protoOf(CharArraySerializer_0).ir = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(CharArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ir(isCharArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(CharArraySerializer_0).jr = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return CharArrayBuilder$CharArrayBuilder_init_$Create$(_this__u8e3s4);
    return new CharArrayBuilder(copyOf(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(CharArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.jr(isCharArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(CharArraySerializer_0).ko = function (size) {
    return CharArrayBuilder$CharArrayBuilder_init_$Create$_0(size);
  };
  protoOf(CharArraySerializer_0).jo = function () {
    return CharArrayBuilder$CharArrayBuilder_init_$Create$_1();
  };
  protoOf(CharArraySerializer_0).kr = function (decoder, index, builder, checkIndex) {
    builder.nr(decoder.dj(this.co_1, index));
  };
  protoOf(CharArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.kr(decoder, index, tmp instanceof CharArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(CharArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.kr(decoder, index, builder instanceof CharArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(CharArraySerializer_0).or = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.ik(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(CharArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.or(encoder, isCharArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var DoubleArraySerializer$instance;
  function DoubleArraySerializer$getInstance() {
    if (DoubleArraySerializer$instance == null)
      new DoubleArraySerializer_0();
    return DoubleArraySerializer$instance;
  }
  function DoubleArraySerializer_0() {
    DoubleArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_10(DoubleCompanionObject$instance));
  }
  protoOf(DoubleArraySerializer_0).rr = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(DoubleArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.rr(isDoubleArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(DoubleArraySerializer_0).sr = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return DoubleArrayBuilder$DoubleArrayBuilder_init_$Create$(_this__u8e3s4);
    return new DoubleArrayBuilder(copyOf_0(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(DoubleArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.sr(isDoubleArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(DoubleArraySerializer_0).ko = function (size) {
    return DoubleArrayBuilder$DoubleArrayBuilder_init_$Create$_0(size);
  };
  protoOf(DoubleArraySerializer_0).jo = function () {
    return DoubleArrayBuilder$DoubleArrayBuilder_init_$Create$_1();
  };
  protoOf(DoubleArraySerializer_0).tr = function (decoder, index, builder, checkIndex) {
    builder.wr(decoder.cj(this.co_1, index));
  };
  protoOf(DoubleArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.tr(decoder, index, tmp instanceof DoubleArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(DoubleArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.tr(decoder, index, builder instanceof DoubleArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(DoubleArraySerializer_0).xr = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.hk(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(DoubleArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.xr(encoder, isDoubleArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var FloatArraySerializer$instance;
  function FloatArraySerializer$getInstance() {
    if (FloatArraySerializer$instance == null)
      new FloatArraySerializer_0();
    return FloatArraySerializer$instance;
  }
  function FloatArraySerializer_0() {
    FloatArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_11(FloatCompanionObject$instance));
  }
  protoOf(FloatArraySerializer_0).as = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(FloatArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.as(isFloatArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(FloatArraySerializer_0).bs = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return FloatArrayBuilder$FloatArrayBuilder_init_$Create$(_this__u8e3s4);
    return new FloatArrayBuilder(copyOf_1(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(FloatArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.bs(isFloatArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(FloatArraySerializer_0).ko = function (size) {
    return FloatArrayBuilder$FloatArrayBuilder_init_$Create$_0(size);
  };
  protoOf(FloatArraySerializer_0).jo = function () {
    return FloatArrayBuilder$FloatArrayBuilder_init_$Create$_1();
  };
  protoOf(FloatArraySerializer_0).cs = function (decoder, index, builder, checkIndex) {
    builder.fs(decoder.bj(this.co_1, index));
  };
  protoOf(FloatArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.cs(decoder, index, tmp instanceof FloatArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(FloatArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.cs(decoder, index, builder instanceof FloatArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(FloatArraySerializer_0).gs = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.gk(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(FloatArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.gs(encoder, isFloatArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var LongArraySerializer$instance;
  function LongArraySerializer$getInstance() {
    if (LongArraySerializer$instance == null)
      new LongArraySerializer_0();
    return LongArraySerializer$instance;
  }
  function LongArraySerializer_0() {
    LongArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_6(Long$Companion$getInstance()));
  }
  protoOf(LongArraySerializer_0).js = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(LongArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.js(isLongArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(LongArraySerializer_0).ks = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return LongArrayBuilder$LongArrayBuilder_init_$Create$(_this__u8e3s4);
    return new LongArrayBuilder(copyOf_2(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(LongArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ks(isLongArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(LongArraySerializer_0).ko = function (size) {
    return LongArrayBuilder$LongArrayBuilder_init_$Create$_0(size);
  };
  protoOf(LongArraySerializer_0).jo = function () {
    return LongArrayBuilder$LongArrayBuilder_init_$Create$_1();
  };
  protoOf(LongArraySerializer_0).ls = function (decoder, index, builder, checkIndex) {
    builder.os(decoder.aj(this.co_1, index));
  };
  protoOf(LongArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.ls(decoder, index, tmp instanceof LongArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(LongArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.ls(decoder, index, builder instanceof LongArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(LongArraySerializer_0).ps = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.fk(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(LongArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.ps(encoder, isLongArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var ULongArraySerializer$instance;
  function ULongArraySerializer$getInstance() {
    if (ULongArraySerializer$instance == null)
      new ULongArraySerializer_0();
    return ULongArraySerializer$instance;
  }
  function ULongArraySerializer_0() {
    ULongArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_2(ULong$Companion$getInstance()));
  }
  protoOf(ULongArraySerializer_0).ss = function (_this__u8e3s4) {
    return ULongArray$__get_size__impl__iuihob(_this__u8e3s4);
  };
  protoOf(ULongArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ss(tmp instanceof ULongArray ? tmp.hf_1 : THROW_CCE());
  };
  protoOf(ULongArraySerializer_0).ts = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === ULongArray$__get_size__impl__iuihob(_this__u8e3s4))
      return ULongArrayBuilder$ULongArrayBuilder_init_$Create$(_this__u8e3s4);
    // Inline function 'kotlin.collections.copyOf' call
    var tmp$ret$0 = ULongArray$__init__impl__fz0jjx(copyOf_2(ULongArray$__get_storage__impl__wn23jt(_this__u8e3s4), expectedSize));
    return new ULongArrayBuilder(tmp$ret$0, ULongArray$__get_size__impl__iuihob(_this__u8e3s4));
  };
  protoOf(ULongArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ts(tmp instanceof ULongArray ? tmp.hf_1 : THROW_CCE(), expectedSize);
  };
  protoOf(ULongArraySerializer_0).ko = function (size) {
    return ULongArrayBuilder$ULongArrayBuilder_init_$Create$_0(size);
  };
  protoOf(ULongArraySerializer_0).jo = function () {
    return ULongArrayBuilder$ULongArrayBuilder_init_$Create$_1();
  };
  protoOf(ULongArraySerializer_0).us = function (decoder, index, builder, checkIndex) {
    // Inline function 'kotlin.toULong' call
    var this_0 = decoder.fj(this.co_1, index).li();
    var tmp$ret$0 = ULong$__init__impl__fjierw(this_0);
    builder.xs(tmp$ret$0);
  };
  protoOf(ULongArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.us(decoder, index, tmp instanceof ULongArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(ULongArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.us(decoder, index, builder instanceof ULongArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(ULongArraySerializer_0).ys = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var tmp = encoder.kk(this.co_1, i);
        // Inline function 'kotlin.ULong.toLong' call
        var this_0 = ULongArray$get_impl_9mm87h(content, i);
        var tmp$ret$0 = ULong$__get_data__impl__cmi1vp(this_0);
        tmp.uj(tmp$ret$0);
      }
       while (inductionVariable < size);
  };
  protoOf(ULongArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.ys(encoder, tmp instanceof ULongArray ? tmp.hf_1 : THROW_CCE(), size);
  };
  var IntArraySerializer$instance;
  function IntArraySerializer$getInstance() {
    if (IntArraySerializer$instance == null)
      new IntArraySerializer_0();
    return IntArraySerializer$instance;
  }
  function IntArraySerializer_0() {
    IntArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_5(IntCompanionObject$instance));
  }
  protoOf(IntArraySerializer_0).bt = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(IntArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.bt(isIntArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(IntArraySerializer_0).ct = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return IntArrayBuilder$IntArrayBuilder_init_$Create$(_this__u8e3s4);
    return new IntArrayBuilder(copyOf_3(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(IntArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ct(isIntArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(IntArraySerializer_0).ko = function (size) {
    return IntArrayBuilder$IntArrayBuilder_init_$Create$_0(size);
  };
  protoOf(IntArraySerializer_0).jo = function () {
    return IntArrayBuilder$IntArrayBuilder_init_$Create$_1();
  };
  protoOf(IntArraySerializer_0).dt = function (decoder, index, builder, checkIndex) {
    builder.gt(decoder.zi(this.co_1, index));
  };
  protoOf(IntArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.dt(decoder, index, tmp instanceof IntArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(IntArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.dt(decoder, index, builder instanceof IntArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(IntArraySerializer_0).ht = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.ek(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(IntArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.ht(encoder, isIntArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var UIntArraySerializer$instance;
  function UIntArraySerializer$getInstance() {
    if (UIntArraySerializer$instance == null)
      new UIntArraySerializer_0();
    return UIntArraySerializer$instance;
  }
  function UIntArraySerializer_0() {
    UIntArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_1(UInt$Companion$getInstance()));
  }
  protoOf(UIntArraySerializer_0).kt = function (_this__u8e3s4) {
    return UIntArray$__get_size__impl__b1m232(_this__u8e3s4);
  };
  protoOf(UIntArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.kt(tmp instanceof UIntArray ? tmp.xe_1 : THROW_CCE());
  };
  protoOf(UIntArraySerializer_0).lt = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === UIntArray$__get_size__impl__b1m232(_this__u8e3s4))
      return UIntArrayBuilder$UIntArrayBuilder_init_$Create$(_this__u8e3s4);
    // Inline function 'kotlin.collections.copyOf' call
    var tmp$ret$0 = UIntArray$__init__impl__z8af7q(copyOf_3(UIntArray$__get_storage__impl__setvsg(_this__u8e3s4), expectedSize));
    return new UIntArrayBuilder(tmp$ret$0, UIntArray$__get_size__impl__b1m232(_this__u8e3s4));
  };
  protoOf(UIntArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.lt(tmp instanceof UIntArray ? tmp.xe_1 : THROW_CCE(), expectedSize);
  };
  protoOf(UIntArraySerializer_0).ko = function (size) {
    return UIntArrayBuilder$UIntArrayBuilder_init_$Create$_0(size);
  };
  protoOf(UIntArraySerializer_0).jo = function () {
    return UIntArrayBuilder$UIntArrayBuilder_init_$Create$_1();
  };
  protoOf(UIntArraySerializer_0).mt = function (decoder, index, builder, checkIndex) {
    // Inline function 'kotlin.toUInt' call
    var this_0 = decoder.fj(this.co_1, index).ki();
    var tmp$ret$0 = UInt$__init__impl__unqkj9(this_0);
    builder.pt(tmp$ret$0);
  };
  protoOf(UIntArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.mt(decoder, index, tmp instanceof UIntArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(UIntArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.mt(decoder, index, builder instanceof UIntArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(UIntArraySerializer_0).qt = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var tmp = encoder.kk(this.co_1, i);
        // Inline function 'kotlin.UInt.toInt' call
        var this_0 = UIntArray$get_impl_5hlxjw(content, i);
        var tmp$ret$0 = UInt$__get_data__impl__yvdep0(this_0);
        tmp.tj(tmp$ret$0);
      }
       while (inductionVariable < size);
  };
  protoOf(UIntArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.qt(encoder, tmp instanceof UIntArray ? tmp.xe_1 : THROW_CCE(), size);
  };
  var ShortArraySerializer$instance;
  function ShortArraySerializer$getInstance() {
    if (ShortArraySerializer$instance == null)
      new ShortArraySerializer_0();
    return ShortArraySerializer$instance;
  }
  function ShortArraySerializer_0() {
    ShortArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_8(ShortCompanionObject$instance));
  }
  protoOf(ShortArraySerializer_0).tt = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(ShortArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.tt(isShortArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(ShortArraySerializer_0).ut = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return ShortArrayBuilder$ShortArrayBuilder_init_$Create$(_this__u8e3s4);
    return new ShortArrayBuilder(copyOf_4(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(ShortArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ut(isShortArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(ShortArraySerializer_0).ko = function (size) {
    return ShortArrayBuilder$ShortArrayBuilder_init_$Create$_0(size);
  };
  protoOf(ShortArraySerializer_0).jo = function () {
    return ShortArrayBuilder$ShortArrayBuilder_init_$Create$_1();
  };
  protoOf(ShortArraySerializer_0).vt = function (decoder, index, builder, checkIndex) {
    builder.yt(decoder.yi(this.co_1, index));
  };
  protoOf(ShortArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.vt(decoder, index, tmp instanceof ShortArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(ShortArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.vt(decoder, index, builder instanceof ShortArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(ShortArraySerializer_0).zt = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.dk(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(ShortArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.zt(encoder, isShortArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var UShortArraySerializer$instance;
  function UShortArraySerializer$getInstance() {
    if (UShortArraySerializer$instance == null)
      new UShortArraySerializer_0();
    return UShortArraySerializer$instance;
  }
  function UShortArraySerializer_0() {
    UShortArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_4(UShort$Companion$getInstance()));
  }
  protoOf(UShortArraySerializer_0).cu = function (_this__u8e3s4) {
    return UShortArray$__get_size__impl__gijssl(_this__u8e3s4);
  };
  protoOf(UShortArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.cu(tmp instanceof UShortArray ? tmp.rf_1 : THROW_CCE());
  };
  protoOf(UShortArraySerializer_0).du = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === UShortArray$__get_size__impl__gijssl(_this__u8e3s4))
      return UShortArrayBuilder$UShortArrayBuilder_init_$Create$(_this__u8e3s4);
    // Inline function 'kotlin.collections.copyOf' call
    var tmp$ret$0 = UShortArray$__init__impl__g8f5o3(copyOf_4(UShortArray$__get_storage__impl__odbr99(_this__u8e3s4), expectedSize));
    return new UShortArrayBuilder(tmp$ret$0, UShortArray$__get_size__impl__gijssl(_this__u8e3s4));
  };
  protoOf(UShortArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.du(tmp instanceof UShortArray ? tmp.rf_1 : THROW_CCE(), expectedSize);
  };
  protoOf(UShortArraySerializer_0).ko = function (size) {
    return UShortArrayBuilder$UShortArrayBuilder_init_$Create$_0(size);
  };
  protoOf(UShortArraySerializer_0).jo = function () {
    return UShortArrayBuilder$UShortArrayBuilder_init_$Create$_1();
  };
  protoOf(UShortArraySerializer_0).eu = function (decoder, index, builder, checkIndex) {
    // Inline function 'kotlin.toUShort' call
    var this_0 = decoder.fj(this.co_1, index).ji();
    var tmp$ret$0 = UShort$__init__impl__7pn4oy(this_0);
    builder.hu(tmp$ret$0);
  };
  protoOf(UShortArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.eu(decoder, index, tmp instanceof UShortArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(UShortArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.eu(decoder, index, builder instanceof UShortArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(UShortArraySerializer_0).iu = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var tmp = encoder.kk(this.co_1, i);
        // Inline function 'kotlin.UShort.toShort' call
        var this_0 = UShortArray$get_impl_hghiaf(content, i);
        var tmp$ret$0 = UShort$__get_data__impl__lsr6bz(this_0);
        tmp.sj(tmp$ret$0);
      }
       while (inductionVariable < size);
  };
  protoOf(UShortArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.iu(encoder, tmp instanceof UShortArray ? tmp.rf_1 : THROW_CCE(), size);
  };
  var ByteArraySerializer$instance;
  function ByteArraySerializer$getInstance() {
    if (ByteArraySerializer$instance == null)
      new ByteArraySerializer_0();
    return ByteArraySerializer$instance;
  }
  function ByteArraySerializer_0() {
    ByteArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_7(ByteCompanionObject$instance));
  }
  protoOf(ByteArraySerializer_0).lu = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(ByteArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.lu(isByteArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(ByteArraySerializer_0).mu = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return ByteArrayBuilder$ByteArrayBuilder_init_$Create$(_this__u8e3s4);
    return new ByteArrayBuilder(copyOf_5(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(ByteArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.mu(isByteArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(ByteArraySerializer_0).ko = function (size) {
    return ByteArrayBuilder$ByteArrayBuilder_init_$Create$_0(size);
  };
  protoOf(ByteArraySerializer_0).jo = function () {
    return ByteArrayBuilder$ByteArrayBuilder_init_$Create$_1();
  };
  protoOf(ByteArraySerializer_0).nu = function (decoder, index, builder, checkIndex) {
    builder.qu(decoder.xi(this.co_1, index));
  };
  protoOf(ByteArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.nu(decoder, index, tmp instanceof ByteArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(ByteArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.nu(decoder, index, builder instanceof ByteArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(ByteArraySerializer_0).ru = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.ck(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(ByteArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.ru(encoder, isByteArray(tmp) ? tmp : THROW_CCE(), size);
  };
  var UByteArraySerializer$instance;
  function UByteArraySerializer$getInstance() {
    if (UByteArraySerializer$instance == null)
      new UByteArraySerializer_0();
    return UByteArraySerializer$instance;
  }
  function UByteArraySerializer_0() {
    UByteArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_3(UByte$Companion$getInstance()));
  }
  protoOf(UByteArraySerializer_0).uu = function (_this__u8e3s4) {
    return UByteArray$__get_size__impl__g71o8f(_this__u8e3s4);
  };
  protoOf(UByteArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.uu(tmp instanceof UByteArray ? tmp.ne_1 : THROW_CCE());
  };
  protoOf(UByteArraySerializer_0).vu = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === UByteArray$__get_size__impl__g71o8f(_this__u8e3s4))
      return UByteArrayBuilder$UByteArrayBuilder_init_$Create$(_this__u8e3s4);
    // Inline function 'kotlin.collections.copyOf' call
    var tmp$ret$0 = UByteArray$__init__impl__r6hmvd(copyOf_5(UByteArray$__get_storage__impl__n13fgz(_this__u8e3s4), expectedSize));
    return new UByteArrayBuilder(tmp$ret$0, UByteArray$__get_size__impl__g71o8f(_this__u8e3s4));
  };
  protoOf(UByteArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.vu(tmp instanceof UByteArray ? tmp.ne_1 : THROW_CCE(), expectedSize);
  };
  protoOf(UByteArraySerializer_0).ko = function (size) {
    return UByteArrayBuilder$UByteArrayBuilder_init_$Create$_0(size);
  };
  protoOf(UByteArraySerializer_0).jo = function () {
    return UByteArrayBuilder$UByteArrayBuilder_init_$Create$_1();
  };
  protoOf(UByteArraySerializer_0).wu = function (decoder, index, builder, checkIndex) {
    // Inline function 'kotlin.toUByte' call
    var this_0 = decoder.fj(this.co_1, index).ii();
    var tmp$ret$0 = UByte$__init__impl__jlrdug(this_0);
    builder.zu(tmp$ret$0);
  };
  protoOf(UByteArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.wu(decoder, index, tmp instanceof UByteArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(UByteArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.wu(decoder, index, builder instanceof UByteArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(UByteArraySerializer_0).av = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        var tmp = encoder.kk(this.co_1, i);
        // Inline function 'kotlin.UByte.toByte' call
        var this_0 = UByteArray$get_impl_5kd94x(content, i);
        var tmp$ret$0 = UByte$__get_data__impl__8eji49(this_0);
        tmp.rj(tmp$ret$0);
      }
       while (inductionVariable < size);
  };
  protoOf(UByteArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.av(encoder, tmp instanceof UByteArray ? tmp.ne_1 : THROW_CCE(), size);
  };
  var BooleanArraySerializer$instance;
  function BooleanArraySerializer$getInstance() {
    if (BooleanArraySerializer$instance == null)
      new BooleanArraySerializer_0();
    return BooleanArraySerializer$instance;
  }
  function BooleanArraySerializer_0() {
    BooleanArraySerializer$instance = this;
    PrimitiveArraySerializer.call(this, serializer_12(BooleanCompanionObject$instance));
  }
  protoOf(BooleanArraySerializer_0).dv = function (_this__u8e3s4) {
    return _this__u8e3s4.length;
  };
  protoOf(BooleanArraySerializer_0).dn = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.dv(isBooleanArray(tmp) ? tmp : THROW_CCE());
  };
  protoOf(BooleanArraySerializer_0).ev = function (_this__u8e3s4, expectedSize) {
    if (expectedSize === _this__u8e3s4.length)
      return BooleanArrayBuilder$BooleanArrayBuilder_init_$Create$(_this__u8e3s4);
    return new BooleanArrayBuilder(copyOf_6(_this__u8e3s4, expectedSize), _this__u8e3s4.length);
  };
  protoOf(BooleanArraySerializer_0).cm = function (_this__u8e3s4, expectedSize) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.ev(isBooleanArray(tmp) ? tmp : THROW_CCE(), expectedSize);
  };
  protoOf(BooleanArraySerializer_0).ko = function (size) {
    return BooleanArrayBuilder$BooleanArrayBuilder_init_$Create$_0(size);
  };
  protoOf(BooleanArraySerializer_0).jo = function () {
    return BooleanArrayBuilder$BooleanArrayBuilder_init_$Create$_1();
  };
  protoOf(BooleanArraySerializer_0).fv = function (decoder, index, builder, checkIndex) {
    builder.iv(decoder.wi(this.co_1, index));
  };
  protoOf(BooleanArraySerializer_0).lm = function (decoder, index, builder, checkIndex) {
    var tmp = ensureNotNull(builder);
    return this.fv(decoder, index, tmp instanceof BooleanArrayBuilder ? tmp : THROW_CCE(), checkIndex);
  };
  protoOf(BooleanArraySerializer_0).lo = function (decoder, index, builder, checkIndex) {
    return this.fv(decoder, index, builder instanceof BooleanArrayBuilder ? builder : THROW_CCE(), checkIndex);
  };
  protoOf(BooleanArraySerializer_0).jv = function (encoder, content, size) {
    var inductionVariable = 0;
    if (inductionVariable < size)
      do {
        var i = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        encoder.bk(this.co_1, i, content[i]);
      }
       while (inductionVariable < size);
  };
  protoOf(BooleanArraySerializer_0).mo = function (encoder, content, size) {
    var tmp = ensureNotNull(content);
    return this.jv(encoder, isBooleanArray(tmp) ? tmp : THROW_CCE(), size);
  };
  function CharArrayBuilder$CharArrayBuilder_init_$Init$(bufferWithData, $this) {
    CharArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function CharArrayBuilder$CharArrayBuilder_init_$Create$(bufferWithData) {
    return CharArrayBuilder$CharArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(CharArrayBuilder)));
  }
  function CharArrayBuilder$CharArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    CharArrayBuilder.call($this, charArray(initialCapacity), 0);
    return $this;
  }
  function CharArrayBuilder$CharArrayBuilder_init_$Create$_0(initialCapacity) {
    return CharArrayBuilder$CharArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(CharArrayBuilder)));
  }
  function CharArrayBuilder$CharArrayBuilder_init_$Init$_1($this) {
    CharArrayBuilder.call($this, charArray(10), 0);
    return $this;
  }
  function CharArrayBuilder$CharArrayBuilder_init_$Create$_1() {
    return CharArrayBuilder$CharArrayBuilder_init_$Init$_1(objectCreate(protoOf(CharArrayBuilder)));
  }
  function CharArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.lr_1 = bufferWithData;
    this.mr_1 = initialPosition;
  }
  protoOf(CharArrayBuilder).eo = function () {
    return this.mr_1;
  };
  protoOf(CharArrayBuilder).oo = function (requiredCapacity) {
    if (this.lr_1.length < requiredCapacity)
      this.lr_1 = copyOf(this.lr_1, coerceAtLeast(requiredCapacity, imul(this.lr_1.length, 2)));
  };
  protoOf(CharArrayBuilder).nr = function (c) {
    this.po();
    var tmp = this.lr_1;
    var _unary__edvuaz = this.mr_1;
    this.mr_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(CharArrayBuilder).go = function () {
    return copyOf(this.lr_1, this.mr_1);
  };
  function DoubleArrayBuilder$DoubleArrayBuilder_init_$Init$(bufferWithData, $this) {
    DoubleArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function DoubleArrayBuilder$DoubleArrayBuilder_init_$Create$(bufferWithData) {
    return DoubleArrayBuilder$DoubleArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(DoubleArrayBuilder)));
  }
  function DoubleArrayBuilder$DoubleArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    DoubleArrayBuilder.call($this, new Float64Array(initialCapacity), 0);
    return $this;
  }
  function DoubleArrayBuilder$DoubleArrayBuilder_init_$Create$_0(initialCapacity) {
    return DoubleArrayBuilder$DoubleArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(DoubleArrayBuilder)));
  }
  function DoubleArrayBuilder$DoubleArrayBuilder_init_$Init$_1($this) {
    DoubleArrayBuilder.call($this, new Float64Array(10), 0);
    return $this;
  }
  function DoubleArrayBuilder$DoubleArrayBuilder_init_$Create$_1() {
    return DoubleArrayBuilder$DoubleArrayBuilder_init_$Init$_1(objectCreate(protoOf(DoubleArrayBuilder)));
  }
  function DoubleArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.ur_1 = bufferWithData;
    this.vr_1 = initialPosition;
  }
  protoOf(DoubleArrayBuilder).eo = function () {
    return this.vr_1;
  };
  protoOf(DoubleArrayBuilder).oo = function (requiredCapacity) {
    if (this.ur_1.length < requiredCapacity)
      this.ur_1 = copyOf_0(this.ur_1, coerceAtLeast(requiredCapacity, imul(this.ur_1.length, 2)));
  };
  protoOf(DoubleArrayBuilder).wr = function (c) {
    this.po();
    var tmp = this.ur_1;
    var _unary__edvuaz = this.vr_1;
    this.vr_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(DoubleArrayBuilder).go = function () {
    return copyOf_0(this.ur_1, this.vr_1);
  };
  function FloatArrayBuilder$FloatArrayBuilder_init_$Init$(bufferWithData, $this) {
    FloatArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function FloatArrayBuilder$FloatArrayBuilder_init_$Create$(bufferWithData) {
    return FloatArrayBuilder$FloatArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(FloatArrayBuilder)));
  }
  function FloatArrayBuilder$FloatArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    FloatArrayBuilder.call($this, new Float32Array(initialCapacity), 0);
    return $this;
  }
  function FloatArrayBuilder$FloatArrayBuilder_init_$Create$_0(initialCapacity) {
    return FloatArrayBuilder$FloatArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(FloatArrayBuilder)));
  }
  function FloatArrayBuilder$FloatArrayBuilder_init_$Init$_1($this) {
    FloatArrayBuilder.call($this, new Float32Array(10), 0);
    return $this;
  }
  function FloatArrayBuilder$FloatArrayBuilder_init_$Create$_1() {
    return FloatArrayBuilder$FloatArrayBuilder_init_$Init$_1(objectCreate(protoOf(FloatArrayBuilder)));
  }
  function FloatArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.ds_1 = bufferWithData;
    this.es_1 = initialPosition;
  }
  protoOf(FloatArrayBuilder).eo = function () {
    return this.es_1;
  };
  protoOf(FloatArrayBuilder).oo = function (requiredCapacity) {
    if (this.ds_1.length < requiredCapacity)
      this.ds_1 = copyOf_1(this.ds_1, coerceAtLeast(requiredCapacity, imul(this.ds_1.length, 2)));
  };
  protoOf(FloatArrayBuilder).fs = function (c) {
    this.po();
    var tmp = this.ds_1;
    var _unary__edvuaz = this.es_1;
    this.es_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(FloatArrayBuilder).go = function () {
    return copyOf_1(this.ds_1, this.es_1);
  };
  function LongArrayBuilder$LongArrayBuilder_init_$Init$(bufferWithData, $this) {
    LongArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function LongArrayBuilder$LongArrayBuilder_init_$Create$(bufferWithData) {
    return LongArrayBuilder$LongArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(LongArrayBuilder)));
  }
  function LongArrayBuilder$LongArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    LongArrayBuilder.call($this, longArray(initialCapacity), 0);
    return $this;
  }
  function LongArrayBuilder$LongArrayBuilder_init_$Create$_0(initialCapacity) {
    return LongArrayBuilder$LongArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(LongArrayBuilder)));
  }
  function LongArrayBuilder$LongArrayBuilder_init_$Init$_1($this) {
    LongArrayBuilder.call($this, longArray(10), 0);
    return $this;
  }
  function LongArrayBuilder$LongArrayBuilder_init_$Create$_1() {
    return LongArrayBuilder$LongArrayBuilder_init_$Init$_1(objectCreate(protoOf(LongArrayBuilder)));
  }
  function LongArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.ms_1 = bufferWithData;
    this.ns_1 = initialPosition;
  }
  protoOf(LongArrayBuilder).eo = function () {
    return this.ns_1;
  };
  protoOf(LongArrayBuilder).oo = function (requiredCapacity) {
    if (this.ms_1.length < requiredCapacity)
      this.ms_1 = copyOf_2(this.ms_1, coerceAtLeast(requiredCapacity, imul(this.ms_1.length, 2)));
  };
  protoOf(LongArrayBuilder).os = function (c) {
    this.po();
    var tmp = this.ms_1;
    var _unary__edvuaz = this.ns_1;
    this.ns_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(LongArrayBuilder).go = function () {
    return copyOf_2(this.ms_1, this.ns_1);
  };
  function ULongArrayBuilder$ULongArrayBuilder_init_$Init$(bufferWithData, $this) {
    ULongArrayBuilder.call($this, bufferWithData, ULongArray$__get_size__impl__iuihob(bufferWithData));
    return $this;
  }
  function ULongArrayBuilder$ULongArrayBuilder_init_$Create$(bufferWithData) {
    return ULongArrayBuilder$ULongArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(ULongArrayBuilder)));
  }
  function ULongArrayBuilder$ULongArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    ULongArrayBuilder.call($this, ULongArray$__init__impl__fz0jjx_0(initialCapacity), 0);
    return $this;
  }
  function ULongArrayBuilder$ULongArrayBuilder_init_$Create$_0(initialCapacity) {
    return ULongArrayBuilder$ULongArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(ULongArrayBuilder)));
  }
  function ULongArrayBuilder$ULongArrayBuilder_init_$Init$_1($this) {
    ULongArrayBuilder.call($this, ULongArray$__init__impl__fz0jjx_0(10), 0);
    return $this;
  }
  function ULongArrayBuilder$ULongArrayBuilder_init_$Create$_1() {
    return ULongArrayBuilder$ULongArrayBuilder_init_$Init$_1(objectCreate(protoOf(ULongArrayBuilder)));
  }
  function ULongArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.vs_1 = bufferWithData;
    this.ws_1 = initialPosition;
  }
  protoOf(ULongArrayBuilder).eo = function () {
    return this.ws_1;
  };
  protoOf(ULongArrayBuilder).oo = function (requiredCapacity) {
    if (ULongArray$__get_size__impl__iuihob(this.vs_1) < requiredCapacity) {
      var tmp0 = this.vs_1;
      // Inline function 'kotlin.collections.copyOf' call
      var newSize = coerceAtLeast(requiredCapacity, imul(ULongArray$__get_size__impl__iuihob(this.vs_1), 2));
      this.vs_1 = ULongArray$__init__impl__fz0jjx(copyOf_2(ULongArray$__get_storage__impl__wn23jt(tmp0), newSize));
    }
  };
  protoOf(ULongArrayBuilder).xs = function (c) {
    this.po();
    var tmp = this.vs_1;
    var _unary__edvuaz = this.ws_1;
    this.ws_1 = _unary__edvuaz + 1 | 0;
    ULongArray$set_impl_iwotcp(tmp, _unary__edvuaz, c);
  };
  protoOf(ULongArrayBuilder).kv = function () {
    var tmp0 = this.vs_1;
    // Inline function 'kotlin.collections.copyOf' call
    var newSize = this.ws_1;
    return ULongArray$__init__impl__fz0jjx(copyOf_2(ULongArray$__get_storage__impl__wn23jt(tmp0), newSize));
  };
  protoOf(ULongArrayBuilder).go = function () {
    return new ULongArray(this.kv());
  };
  function IntArrayBuilder$IntArrayBuilder_init_$Init$(bufferWithData, $this) {
    IntArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function IntArrayBuilder$IntArrayBuilder_init_$Create$(bufferWithData) {
    return IntArrayBuilder$IntArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(IntArrayBuilder)));
  }
  function IntArrayBuilder$IntArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    IntArrayBuilder.call($this, new Int32Array(initialCapacity), 0);
    return $this;
  }
  function IntArrayBuilder$IntArrayBuilder_init_$Create$_0(initialCapacity) {
    return IntArrayBuilder$IntArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(IntArrayBuilder)));
  }
  function IntArrayBuilder$IntArrayBuilder_init_$Init$_1($this) {
    IntArrayBuilder.call($this, new Int32Array(10), 0);
    return $this;
  }
  function IntArrayBuilder$IntArrayBuilder_init_$Create$_1() {
    return IntArrayBuilder$IntArrayBuilder_init_$Init$_1(objectCreate(protoOf(IntArrayBuilder)));
  }
  function IntArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.et_1 = bufferWithData;
    this.ft_1 = initialPosition;
  }
  protoOf(IntArrayBuilder).eo = function () {
    return this.ft_1;
  };
  protoOf(IntArrayBuilder).oo = function (requiredCapacity) {
    if (this.et_1.length < requiredCapacity)
      this.et_1 = copyOf_3(this.et_1, coerceAtLeast(requiredCapacity, imul(this.et_1.length, 2)));
  };
  protoOf(IntArrayBuilder).gt = function (c) {
    this.po();
    var tmp = this.et_1;
    var _unary__edvuaz = this.ft_1;
    this.ft_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(IntArrayBuilder).go = function () {
    return copyOf_3(this.et_1, this.ft_1);
  };
  function UIntArrayBuilder$UIntArrayBuilder_init_$Init$(bufferWithData, $this) {
    UIntArrayBuilder.call($this, bufferWithData, UIntArray$__get_size__impl__b1m232(bufferWithData));
    return $this;
  }
  function UIntArrayBuilder$UIntArrayBuilder_init_$Create$(bufferWithData) {
    return UIntArrayBuilder$UIntArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(UIntArrayBuilder)));
  }
  function UIntArrayBuilder$UIntArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    UIntArrayBuilder.call($this, UIntArray$__init__impl__z8af7q_0(initialCapacity), 0);
    return $this;
  }
  function UIntArrayBuilder$UIntArrayBuilder_init_$Create$_0(initialCapacity) {
    return UIntArrayBuilder$UIntArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(UIntArrayBuilder)));
  }
  function UIntArrayBuilder$UIntArrayBuilder_init_$Init$_1($this) {
    UIntArrayBuilder.call($this, UIntArray$__init__impl__z8af7q_0(10), 0);
    return $this;
  }
  function UIntArrayBuilder$UIntArrayBuilder_init_$Create$_1() {
    return UIntArrayBuilder$UIntArrayBuilder_init_$Init$_1(objectCreate(protoOf(UIntArrayBuilder)));
  }
  function UIntArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.nt_1 = bufferWithData;
    this.ot_1 = initialPosition;
  }
  protoOf(UIntArrayBuilder).eo = function () {
    return this.ot_1;
  };
  protoOf(UIntArrayBuilder).oo = function (requiredCapacity) {
    if (UIntArray$__get_size__impl__b1m232(this.nt_1) < requiredCapacity) {
      var tmp0 = this.nt_1;
      // Inline function 'kotlin.collections.copyOf' call
      var newSize = coerceAtLeast(requiredCapacity, imul(UIntArray$__get_size__impl__b1m232(this.nt_1), 2));
      this.nt_1 = UIntArray$__init__impl__z8af7q(copyOf_3(UIntArray$__get_storage__impl__setvsg(tmp0), newSize));
    }
  };
  protoOf(UIntArrayBuilder).pt = function (c) {
    this.po();
    var tmp = this.nt_1;
    var _unary__edvuaz = this.ot_1;
    this.ot_1 = _unary__edvuaz + 1 | 0;
    UIntArray$set_impl_3sgnlc(tmp, _unary__edvuaz, c);
  };
  protoOf(UIntArrayBuilder).lv = function () {
    var tmp0 = this.nt_1;
    // Inline function 'kotlin.collections.copyOf' call
    var newSize = this.ot_1;
    return UIntArray$__init__impl__z8af7q(copyOf_3(UIntArray$__get_storage__impl__setvsg(tmp0), newSize));
  };
  protoOf(UIntArrayBuilder).go = function () {
    return new UIntArray(this.lv());
  };
  function ShortArrayBuilder$ShortArrayBuilder_init_$Init$(bufferWithData, $this) {
    ShortArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function ShortArrayBuilder$ShortArrayBuilder_init_$Create$(bufferWithData) {
    return ShortArrayBuilder$ShortArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(ShortArrayBuilder)));
  }
  function ShortArrayBuilder$ShortArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    ShortArrayBuilder.call($this, new Int16Array(initialCapacity), 0);
    return $this;
  }
  function ShortArrayBuilder$ShortArrayBuilder_init_$Create$_0(initialCapacity) {
    return ShortArrayBuilder$ShortArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(ShortArrayBuilder)));
  }
  function ShortArrayBuilder$ShortArrayBuilder_init_$Init$_1($this) {
    ShortArrayBuilder.call($this, new Int16Array(10), 0);
    return $this;
  }
  function ShortArrayBuilder$ShortArrayBuilder_init_$Create$_1() {
    return ShortArrayBuilder$ShortArrayBuilder_init_$Init$_1(objectCreate(protoOf(ShortArrayBuilder)));
  }
  function ShortArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.wt_1 = bufferWithData;
    this.xt_1 = initialPosition;
  }
  protoOf(ShortArrayBuilder).eo = function () {
    return this.xt_1;
  };
  protoOf(ShortArrayBuilder).oo = function (requiredCapacity) {
    if (this.wt_1.length < requiredCapacity)
      this.wt_1 = copyOf_4(this.wt_1, coerceAtLeast(requiredCapacity, imul(this.wt_1.length, 2)));
  };
  protoOf(ShortArrayBuilder).yt = function (c) {
    this.po();
    var tmp = this.wt_1;
    var _unary__edvuaz = this.xt_1;
    this.xt_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(ShortArrayBuilder).go = function () {
    return copyOf_4(this.wt_1, this.xt_1);
  };
  function UShortArrayBuilder$UShortArrayBuilder_init_$Init$(bufferWithData, $this) {
    UShortArrayBuilder.call($this, bufferWithData, UShortArray$__get_size__impl__gijssl(bufferWithData));
    return $this;
  }
  function UShortArrayBuilder$UShortArrayBuilder_init_$Create$(bufferWithData) {
    return UShortArrayBuilder$UShortArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(UShortArrayBuilder)));
  }
  function UShortArrayBuilder$UShortArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    UShortArrayBuilder.call($this, UShortArray$__init__impl__g8f5o3_0(initialCapacity), 0);
    return $this;
  }
  function UShortArrayBuilder$UShortArrayBuilder_init_$Create$_0(initialCapacity) {
    return UShortArrayBuilder$UShortArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(UShortArrayBuilder)));
  }
  function UShortArrayBuilder$UShortArrayBuilder_init_$Init$_1($this) {
    UShortArrayBuilder.call($this, UShortArray$__init__impl__g8f5o3_0(10), 0);
    return $this;
  }
  function UShortArrayBuilder$UShortArrayBuilder_init_$Create$_1() {
    return UShortArrayBuilder$UShortArrayBuilder_init_$Init$_1(objectCreate(protoOf(UShortArrayBuilder)));
  }
  function UShortArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.fu_1 = bufferWithData;
    this.gu_1 = initialPosition;
  }
  protoOf(UShortArrayBuilder).eo = function () {
    return this.gu_1;
  };
  protoOf(UShortArrayBuilder).oo = function (requiredCapacity) {
    if (UShortArray$__get_size__impl__gijssl(this.fu_1) < requiredCapacity) {
      var tmp0 = this.fu_1;
      // Inline function 'kotlin.collections.copyOf' call
      var newSize = coerceAtLeast(requiredCapacity, imul(UShortArray$__get_size__impl__gijssl(this.fu_1), 2));
      this.fu_1 = UShortArray$__init__impl__g8f5o3(copyOf_4(UShortArray$__get_storage__impl__odbr99(tmp0), newSize));
    }
  };
  protoOf(UShortArrayBuilder).hu = function (c) {
    this.po();
    var tmp = this.fu_1;
    var _unary__edvuaz = this.gu_1;
    this.gu_1 = _unary__edvuaz + 1 | 0;
    UShortArray$set_impl_qqk3fn(tmp, _unary__edvuaz, c);
  };
  protoOf(UShortArrayBuilder).mv = function () {
    var tmp0 = this.fu_1;
    // Inline function 'kotlin.collections.copyOf' call
    var newSize = this.gu_1;
    return UShortArray$__init__impl__g8f5o3(copyOf_4(UShortArray$__get_storage__impl__odbr99(tmp0), newSize));
  };
  protoOf(UShortArrayBuilder).go = function () {
    return new UShortArray(this.mv());
  };
  function ByteArrayBuilder$ByteArrayBuilder_init_$Init$(bufferWithData, $this) {
    ByteArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function ByteArrayBuilder$ByteArrayBuilder_init_$Create$(bufferWithData) {
    return ByteArrayBuilder$ByteArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(ByteArrayBuilder)));
  }
  function ByteArrayBuilder$ByteArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    ByteArrayBuilder.call($this, new Int8Array(initialCapacity), 0);
    return $this;
  }
  function ByteArrayBuilder$ByteArrayBuilder_init_$Create$_0(initialCapacity) {
    return ByteArrayBuilder$ByteArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(ByteArrayBuilder)));
  }
  function ByteArrayBuilder$ByteArrayBuilder_init_$Init$_1($this) {
    ByteArrayBuilder.call($this, new Int8Array(10), 0);
    return $this;
  }
  function ByteArrayBuilder$ByteArrayBuilder_init_$Create$_1() {
    return ByteArrayBuilder$ByteArrayBuilder_init_$Init$_1(objectCreate(protoOf(ByteArrayBuilder)));
  }
  function ByteArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.ou_1 = bufferWithData;
    this.pu_1 = initialPosition;
  }
  protoOf(ByteArrayBuilder).eo = function () {
    return this.pu_1;
  };
  protoOf(ByteArrayBuilder).oo = function (requiredCapacity) {
    if (this.ou_1.length < requiredCapacity)
      this.ou_1 = copyOf_5(this.ou_1, coerceAtLeast(requiredCapacity, imul(this.ou_1.length, 2)));
  };
  protoOf(ByteArrayBuilder).qu = function (c) {
    this.po();
    var tmp = this.ou_1;
    var _unary__edvuaz = this.pu_1;
    this.pu_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(ByteArrayBuilder).go = function () {
    return copyOf_5(this.ou_1, this.pu_1);
  };
  function UByteArrayBuilder$UByteArrayBuilder_init_$Init$(bufferWithData, $this) {
    UByteArrayBuilder.call($this, bufferWithData, UByteArray$__get_size__impl__g71o8f(bufferWithData));
    return $this;
  }
  function UByteArrayBuilder$UByteArrayBuilder_init_$Create$(bufferWithData) {
    return UByteArrayBuilder$UByteArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(UByteArrayBuilder)));
  }
  function UByteArrayBuilder$UByteArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    UByteArrayBuilder.call($this, UByteArray$__init__impl__r6hmvd_0(initialCapacity), 0);
    return $this;
  }
  function UByteArrayBuilder$UByteArrayBuilder_init_$Create$_0(initialCapacity) {
    return UByteArrayBuilder$UByteArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(UByteArrayBuilder)));
  }
  function UByteArrayBuilder$UByteArrayBuilder_init_$Init$_1($this) {
    UByteArrayBuilder.call($this, UByteArray$__init__impl__r6hmvd_0(10), 0);
    return $this;
  }
  function UByteArrayBuilder$UByteArrayBuilder_init_$Create$_1() {
    return UByteArrayBuilder$UByteArrayBuilder_init_$Init$_1(objectCreate(protoOf(UByteArrayBuilder)));
  }
  function UByteArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.xu_1 = bufferWithData;
    this.yu_1 = initialPosition;
  }
  protoOf(UByteArrayBuilder).eo = function () {
    return this.yu_1;
  };
  protoOf(UByteArrayBuilder).oo = function (requiredCapacity) {
    if (UByteArray$__get_size__impl__g71o8f(this.xu_1) < requiredCapacity) {
      var tmp0 = this.xu_1;
      // Inline function 'kotlin.collections.copyOf' call
      var newSize = coerceAtLeast(requiredCapacity, imul(UByteArray$__get_size__impl__g71o8f(this.xu_1), 2));
      this.xu_1 = UByteArray$__init__impl__r6hmvd(copyOf_5(UByteArray$__get_storage__impl__n13fgz(tmp0), newSize));
    }
  };
  protoOf(UByteArrayBuilder).zu = function (c) {
    this.po();
    var tmp = this.xu_1;
    var _unary__edvuaz = this.yu_1;
    this.yu_1 = _unary__edvuaz + 1 | 0;
    UByteArray$set_impl_eufua5(tmp, _unary__edvuaz, c);
  };
  protoOf(UByteArrayBuilder).nv = function () {
    var tmp0 = this.xu_1;
    // Inline function 'kotlin.collections.copyOf' call
    var newSize = this.yu_1;
    return UByteArray$__init__impl__r6hmvd(copyOf_5(UByteArray$__get_storage__impl__n13fgz(tmp0), newSize));
  };
  protoOf(UByteArrayBuilder).go = function () {
    return new UByteArray(this.nv());
  };
  function BooleanArrayBuilder$BooleanArrayBuilder_init_$Init$(bufferWithData, $this) {
    BooleanArrayBuilder.call($this, bufferWithData, bufferWithData.length);
    return $this;
  }
  function BooleanArrayBuilder$BooleanArrayBuilder_init_$Create$(bufferWithData) {
    return BooleanArrayBuilder$BooleanArrayBuilder_init_$Init$(bufferWithData, objectCreate(protoOf(BooleanArrayBuilder)));
  }
  function BooleanArrayBuilder$BooleanArrayBuilder_init_$Init$_0(initialCapacity, $this) {
    BooleanArrayBuilder.call($this, booleanArray(initialCapacity), 0);
    return $this;
  }
  function BooleanArrayBuilder$BooleanArrayBuilder_init_$Create$_0(initialCapacity) {
    return BooleanArrayBuilder$BooleanArrayBuilder_init_$Init$_0(initialCapacity, objectCreate(protoOf(BooleanArrayBuilder)));
  }
  function BooleanArrayBuilder$BooleanArrayBuilder_init_$Init$_1($this) {
    BooleanArrayBuilder.call($this, booleanArray(10), 0);
    return $this;
  }
  function BooleanArrayBuilder$BooleanArrayBuilder_init_$Create$_1() {
    return BooleanArrayBuilder$BooleanArrayBuilder_init_$Init$_1(objectCreate(protoOf(BooleanArrayBuilder)));
  }
  function BooleanArrayBuilder(bufferWithData, initialPosition) {
    PrimitiveArrayBuilder.call(this);
    this.gv_1 = bufferWithData;
    this.hv_1 = initialPosition;
  }
  protoOf(BooleanArrayBuilder).eo = function () {
    return this.hv_1;
  };
  protoOf(BooleanArrayBuilder).oo = function (requiredCapacity) {
    if (this.gv_1.length < requiredCapacity)
      this.gv_1 = copyOf_6(this.gv_1, coerceAtLeast(requiredCapacity, imul(this.gv_1.length, 2)));
  };
  protoOf(BooleanArrayBuilder).iv = function (c) {
    this.po();
    var tmp = this.gv_1;
    var _unary__edvuaz = this.hv_1;
    this.hv_1 = _unary__edvuaz + 1 | 0;
    tmp[_unary__edvuaz] = c;
  };
  protoOf(BooleanArrayBuilder).go = function () {
    return copyOf_6(this.gv_1, this.hv_1);
  };
  function get_BUILTIN_SERIALIZERS() {
    _init_properties_Primitives_kt__k0eto4();
    return BUILTIN_SERIALIZERS;
  }
  var BUILTIN_SERIALIZERS;
  var StringSerializer$instance;
  function StringSerializer$getInstance() {
    if (StringSerializer$instance == null)
      new StringSerializer();
    return StringSerializer$instance;
  }
  function StringSerializer() {
    StringSerializer$instance = this;
    this.ov_1 = new PrimitiveSerialDescriptor_0('kotlin.String', PrimitiveKind$STRING$getInstance());
  }
  protoOf(StringSerializer).sf = function () {
    return this.ov_1;
  };
  protoOf(StringSerializer).pv = function (encoder, value) {
    return encoder.yj(value);
  };
  protoOf(StringSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.pv(encoder, typeof tmp === 'string' ? tmp : THROW_CCE());
  };
  protoOf(StringSerializer).uf = function (decoder) {
    return decoder.pi();
  };
  function PrimitiveSerialDescriptor$error($this) {
    throw IllegalStateException$IllegalStateException_init_$Create$('Primitive descriptor ' + $this.qv_1 + ' does not have elements');
  }
  function PrimitiveSerialDescriptor_0(serialName, kind) {
    this.qv_1 = serialName;
    this.rv_1 = kind;
  }
  protoOf(PrimitiveSerialDescriptor_0).xg = function () {
    return this.qv_1;
  };
  protoOf(PrimitiveSerialDescriptor_0).yg = function () {
    return this.rv_1;
  };
  protoOf(PrimitiveSerialDescriptor_0).ah = function () {
    return 0;
  };
  protoOf(PrimitiveSerialDescriptor_0).ch = function (index) {
    PrimitiveSerialDescriptor$error(this);
  };
  protoOf(PrimitiveSerialDescriptor_0).dh = function (name) {
    PrimitiveSerialDescriptor$error(this);
  };
  protoOf(PrimitiveSerialDescriptor_0).gh = function (index) {
    PrimitiveSerialDescriptor$error(this);
  };
  protoOf(PrimitiveSerialDescriptor_0).fh = function (index) {
    PrimitiveSerialDescriptor$error(this);
  };
  protoOf(PrimitiveSerialDescriptor_0).eh = function (index) {
    PrimitiveSerialDescriptor$error(this);
  };
  protoOf(PrimitiveSerialDescriptor_0).toString = function () {
    return 'PrimitiveDescriptor(' + this.qv_1 + ')';
  };
  protoOf(PrimitiveSerialDescriptor_0).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof PrimitiveSerialDescriptor_0))
      return false;
    if (this.qv_1 === other.qv_1 && equals(this.rv_1, other.rv_1))
      return true;
    return false;
  };
  protoOf(PrimitiveSerialDescriptor_0).hashCode = function () {
    return getStringHashCode(this.qv_1) + imul(31, this.rv_1.hashCode()) | 0;
  };
  function builtinSerializerOrNull(_this__u8e3s4) {
    _init_properties_Primitives_kt__k0eto4();
    var tmp = get_BUILTIN_SERIALIZERS().d2(_this__u8e3s4);
    return tmp == null || isInterface(tmp, KSerializer) ? tmp : THROW_CCE();
  }
  var IntSerializer$instance;
  function IntSerializer$getInstance() {
    if (IntSerializer$instance == null)
      new IntSerializer();
    return IntSerializer$instance;
  }
  function IntSerializer() {
    IntSerializer$instance = this;
    this.sv_1 = new PrimitiveSerialDescriptor_0('kotlin.Int', PrimitiveKind$INT$getInstance());
  }
  protoOf(IntSerializer).sf = function () {
    return this.sv_1;
  };
  protoOf(IntSerializer).tv = function (encoder, value) {
    return encoder.tj(value);
  };
  protoOf(IntSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.tv(encoder, typeof tmp === 'number' ? tmp : THROW_CCE());
  };
  protoOf(IntSerializer).uf = function (decoder) {
    return decoder.ki();
  };
  var LongSerializer$instance;
  function LongSerializer$getInstance() {
    if (LongSerializer$instance == null)
      new LongSerializer();
    return LongSerializer$instance;
  }
  function LongSerializer() {
    LongSerializer$instance = this;
    this.uv_1 = new PrimitiveSerialDescriptor_0('kotlin.Long', PrimitiveKind$LONG$getInstance());
  }
  protoOf(LongSerializer).sf = function () {
    return this.uv_1;
  };
  protoOf(LongSerializer).vv = function (encoder, value) {
    return encoder.uj(value);
  };
  protoOf(LongSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.vv(encoder, tmp instanceof Long ? tmp : THROW_CCE());
  };
  protoOf(LongSerializer).uf = function (decoder) {
    return decoder.li();
  };
  var ByteSerializer$instance;
  function ByteSerializer$getInstance() {
    if (ByteSerializer$instance == null)
      new ByteSerializer();
    return ByteSerializer$instance;
  }
  function ByteSerializer() {
    ByteSerializer$instance = this;
    this.wv_1 = new PrimitiveSerialDescriptor_0('kotlin.Byte', PrimitiveKind$BYTE$getInstance());
  }
  protoOf(ByteSerializer).sf = function () {
    return this.wv_1;
  };
  protoOf(ByteSerializer).xv = function (encoder, value) {
    return encoder.rj(value);
  };
  protoOf(ByteSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.xv(encoder, typeof tmp === 'number' ? tmp : THROW_CCE());
  };
  protoOf(ByteSerializer).uf = function (decoder) {
    return decoder.ii();
  };
  var ShortSerializer$instance;
  function ShortSerializer$getInstance() {
    if (ShortSerializer$instance == null)
      new ShortSerializer();
    return ShortSerializer$instance;
  }
  function ShortSerializer() {
    ShortSerializer$instance = this;
    this.yv_1 = new PrimitiveSerialDescriptor_0('kotlin.Short', PrimitiveKind$SHORT$getInstance());
  }
  protoOf(ShortSerializer).sf = function () {
    return this.yv_1;
  };
  protoOf(ShortSerializer).zv = function (encoder, value) {
    return encoder.sj(value);
  };
  protoOf(ShortSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.zv(encoder, typeof tmp === 'number' ? tmp : THROW_CCE());
  };
  protoOf(ShortSerializer).uf = function (decoder) {
    return decoder.ji();
  };
  var CharSerializer$instance;
  function CharSerializer$getInstance() {
    if (CharSerializer$instance == null)
      new CharSerializer();
    return CharSerializer$instance;
  }
  function CharSerializer() {
    CharSerializer$instance = this;
    this.aw_1 = new PrimitiveSerialDescriptor_0('kotlin.Char', PrimitiveKind$CHAR$getInstance());
  }
  protoOf(CharSerializer).sf = function () {
    return this.aw_1;
  };
  protoOf(CharSerializer).bw = function (encoder, value) {
    return encoder.xj(value);
  };
  protoOf(CharSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.bw(encoder, tmp instanceof Char ? tmp.l1_1 : THROW_CCE());
  };
  protoOf(CharSerializer).cw = function (decoder) {
    return decoder.oi();
  };
  protoOf(CharSerializer).uf = function (decoder) {
    return new Char(this.cw(decoder));
  };
  var DoubleSerializer$instance;
  function DoubleSerializer$getInstance() {
    if (DoubleSerializer$instance == null)
      new DoubleSerializer();
    return DoubleSerializer$instance;
  }
  function DoubleSerializer() {
    DoubleSerializer$instance = this;
    this.dw_1 = new PrimitiveSerialDescriptor_0('kotlin.Double', PrimitiveKind$DOUBLE$getInstance());
  }
  protoOf(DoubleSerializer).sf = function () {
    return this.dw_1;
  };
  protoOf(DoubleSerializer).ew = function (encoder, value) {
    return encoder.wj(value);
  };
  protoOf(DoubleSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.ew(encoder, typeof tmp === 'number' ? tmp : THROW_CCE());
  };
  protoOf(DoubleSerializer).uf = function (decoder) {
    return decoder.ni();
  };
  var FloatSerializer$instance;
  function FloatSerializer$getInstance() {
    if (FloatSerializer$instance == null)
      new FloatSerializer();
    return FloatSerializer$instance;
  }
  function FloatSerializer() {
    FloatSerializer$instance = this;
    this.fw_1 = new PrimitiveSerialDescriptor_0('kotlin.Float', PrimitiveKind$FLOAT$getInstance());
  }
  protoOf(FloatSerializer).sf = function () {
    return this.fw_1;
  };
  protoOf(FloatSerializer).gw = function (encoder, value) {
    return encoder.vj(value);
  };
  protoOf(FloatSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.gw(encoder, typeof tmp === 'number' ? tmp : THROW_CCE());
  };
  protoOf(FloatSerializer).uf = function (decoder) {
    return decoder.mi();
  };
  var BooleanSerializer$instance;
  function BooleanSerializer$getInstance() {
    if (BooleanSerializer$instance == null)
      new BooleanSerializer();
    return BooleanSerializer$instance;
  }
  function BooleanSerializer() {
    BooleanSerializer$instance = this;
    this.hw_1 = new PrimitiveSerialDescriptor_0('kotlin.Boolean', PrimitiveKind$BOOLEAN$getInstance());
  }
  protoOf(BooleanSerializer).sf = function () {
    return this.hw_1;
  };
  protoOf(BooleanSerializer).iw = function (encoder, value) {
    return encoder.qj(value);
  };
  protoOf(BooleanSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.iw(encoder, typeof tmp === 'boolean' ? tmp : THROW_CCE());
  };
  protoOf(BooleanSerializer).uf = function (decoder) {
    return decoder.hi();
  };
  var UnitSerializer$instance;
  function UnitSerializer$getInstance() {
    if (UnitSerializer$instance == null)
      new UnitSerializer();
    return UnitSerializer$instance;
  }
  function UnitSerializer() {
    UnitSerializer$instance = this;
    this.jw_1 = new ObjectSerializer('kotlin.Unit', Unit$instance);
  }
  protoOf(UnitSerializer).sf = function () {
    return this.jw_1.sf();
  };
  protoOf(UnitSerializer).kw = function (encoder, value) {
    this.jw_1.ig(encoder, Unit$instance);
  };
  protoOf(UnitSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.kw(encoder, tmp instanceof Unit ? tmp : THROW_CCE());
  };
  protoOf(UnitSerializer).lw = function (decoder) {
    this.jw_1.uf(decoder);
  };
  protoOf(UnitSerializer).uf = function (decoder) {
    this.lw(decoder);
    return Unit$instance;
  };
  function PrimitiveDescriptorSafe(serialName, kind) {
    _init_properties_Primitives_kt__k0eto4();
    checkNameIsNotAPrimitive(serialName);
    return new PrimitiveSerialDescriptor_0(serialName, kind);
  }
  function checkNameIsNotAPrimitive(serialName) {
    _init_properties_Primitives_kt__k0eto4();
    var values = get_BUILTIN_SERIALIZERS().f2();
    var _iterator__ex2g4s = values.t();
    while (_iterator__ex2g4s.u()) {
      var primitive = _iterator__ex2g4s.v();
      var primitiveName = primitive.sf().xg();
      if (serialName === primitiveName) {
        throw IllegalArgumentException$IllegalArgumentException_init_$Create$(trimIndent('\n                The name of serial descriptor should uniquely identify associated serializer.\n                For serial name ' + serialName + ' there already exists ' + getKClassFromExpression(primitive).o() + '.\n                Please refer to SerialDescriptor documentation for additional information.\n            '));
      }
    }
  }
  var properties_initialized_Primitives_kt_6dpii6;
  function _init_properties_Primitives_kt__k0eto4() {
    var state = properties_initialized_Primitives_kt_6dpii6;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_Primitives_kt_6dpii6 = 0;
    try {
      BUILTIN_SERIALIZERS = initBuiltins();
    } catch ($p) {
      var reason = $p;
      properties_initialized_Primitives_kt_6dpii6 = 2;
      staticInitializationFailure(reason);
    }
  }
  var NamedValueDecoder$static_init_state;
  function NamedValueDecoder$static_init() {
    var state = NamedValueDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(NamedValueDecoder);
    }
    NamedValueDecoder$static_init_state = 0;
    try {
      TaggedDecoder$static_init();
    } catch ($p) {
      var reason = $p;
      NamedValueDecoder$static_init_state = 2;
      staticInitializationFailure(reason);
    }
  }
  function NamedValueDecoder() {
    NamedValueDecoder$static_init();
    TaggedDecoder.call(this);
  }
  protoOf(NamedValueDecoder).ow = function (_this__u8e3s4, index) {
    return this.qw(this.pw(_this__u8e3s4, index));
  };
  protoOf(NamedValueDecoder).qw = function (nestedName) {
    var tmp0_elvis_lhs = this.tw();
    return this.uw(tmp0_elvis_lhs == null ? '' : tmp0_elvis_lhs, nestedName);
  };
  protoOf(NamedValueDecoder).pw = function (descriptor, index) {
    return descriptor.ch(index);
  };
  protoOf(NamedValueDecoder).uw = function (parentName, childName) {
    var tmp;
    // Inline function 'kotlin.text.isEmpty' call
    if (charSequenceLength(parentName) === 0) {
      tmp = childName;
    } else {
      tmp = parentName + '.' + childName;
    }
    return tmp;
  };
  protoOf(NamedValueDecoder).vw = function () {
    return this.rw_1.r() ? '$' : joinToString(this.rw_1, '.', '$.');
  };
  var TaggedDecoder$static_init_state;
  function TaggedDecoder$static_init() {
    var state = TaggedDecoder$static_init_state;
    if (!state)
      return Unit$instance;
    if (state === 2) {
      staticInitializationFailureWithClassName(TaggedDecoder);
    }
    TaggedDecoder$static_init_state = 0;
  }
  function TaggedDecoder$tagBlock($this, tag, block) {
    $this.jx(tag);
    var r = block();
    if (!$this.sw_1) {
      $this.kx();
    }
    $this.sw_1 = false;
    return r;
  }
  function TaggedDecoder$TaggedDecoder$decodeSerializableElement$lambda(this$0, $deserializer, $previousValue) {
    return function () {
      return this$0.si($deserializer, $previousValue);
    };
  }
  function TaggedDecoder$TaggedDecoder$decodeNullableSerializableElement$lambda(this$0, $deserializer, $previousValue) {
    return function () {
      var tmp0 = this$0;
      // Inline function 'kotlinx.serialization.encoding.decodeIfNullable' call
      var isNullabilitySupported = $deserializer.sf().tg();
      var tmp;
      if (isNullabilitySupported || tmp0.fi()) {
        tmp = this$0.si($deserializer, $previousValue);
      } else {
        tmp = tmp0.gi();
      }
      return tmp;
    };
  }
  function TaggedDecoder() {
    TaggedDecoder$static_init();
    // Inline function 'kotlin.collections.arrayListOf' call
    this.rw_1 = ArrayList$ArrayList_init_$Create$_0();
    this.sw_1 = false;
  }
  protoOf(TaggedDecoder).jj = function () {
    return EmptySerializersModule_0();
  };
  protoOf(TaggedDecoder).ww = function (tag) {
    throw SerializationException$SerializationException_init_$Create$_0(toString(getKClassFromExpression(this)) + " can't retrieve untyped values");
  };
  protoOf(TaggedDecoder).xw = function (tag) {
    return true;
  };
  protoOf(TaggedDecoder).yw = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'boolean' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).zw = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).ax = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).bx = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).cx = function (tag) {
    var tmp = this.ww(tag);
    return tmp instanceof Long ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).dx = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).ex = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).fx = function (tag) {
    var tmp = this.ww(tag);
    return tmp instanceof Char ? tmp.l1_1 : THROW_CCE();
  };
  protoOf(TaggedDecoder).gx = function (tag) {
    var tmp = this.ww(tag);
    return typeof tmp === 'string' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).hx = function (tag, enumDescriptor) {
    var tmp = this.ww(tag);
    return typeof tmp === 'number' ? tmp : THROW_CCE();
  };
  protoOf(TaggedDecoder).ix = function (tag, inlineDescriptor) {
    // Inline function 'kotlin.apply' call
    this.jx(tag);
    return this;
  };
  protoOf(TaggedDecoder).si = function (deserializer, previousValue) {
    return this.ti(deserializer);
  };
  protoOf(TaggedDecoder).ri = function (descriptor) {
    return this.ix(this.kx(), descriptor);
  };
  protoOf(TaggedDecoder).fi = function () {
    var tmp0_elvis_lhs = this.tw();
    var tmp;
    if (tmp0_elvis_lhs == null) {
      return false;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    var currentTag = tmp;
    return this.xw(currentTag);
  };
  protoOf(TaggedDecoder).gi = function () {
    return null;
  };
  protoOf(TaggedDecoder).hi = function () {
    return this.yw(this.kx());
  };
  protoOf(TaggedDecoder).ii = function () {
    return this.zw(this.kx());
  };
  protoOf(TaggedDecoder).ji = function () {
    return this.ax(this.kx());
  };
  protoOf(TaggedDecoder).ki = function () {
    return this.bx(this.kx());
  };
  protoOf(TaggedDecoder).li = function () {
    return this.cx(this.kx());
  };
  protoOf(TaggedDecoder).mi = function () {
    return this.dx(this.kx());
  };
  protoOf(TaggedDecoder).ni = function () {
    return this.ex(this.kx());
  };
  protoOf(TaggedDecoder).oi = function () {
    return this.fx(this.kx());
  };
  protoOf(TaggedDecoder).pi = function () {
    return this.gx(this.kx());
  };
  protoOf(TaggedDecoder).qi = function (enumDescriptor) {
    return this.hx(this.kx(), enumDescriptor);
  };
  protoOf(TaggedDecoder).ui = function (descriptor) {
    return this;
  };
  protoOf(TaggedDecoder).vi = function (descriptor) {
  };
  protoOf(TaggedDecoder).wi = function (descriptor, index) {
    return this.yw(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).xi = function (descriptor, index) {
    return this.zw(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).yi = function (descriptor, index) {
    return this.ax(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).zi = function (descriptor, index) {
    return this.bx(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).aj = function (descriptor, index) {
    return this.cx(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).bj = function (descriptor, index) {
    return this.dx(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).cj = function (descriptor, index) {
    return this.ex(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).dj = function (descriptor, index) {
    return this.fx(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).ej = function (descriptor, index) {
    return this.gx(this.ow(descriptor, index));
  };
  protoOf(TaggedDecoder).fj = function (descriptor, index) {
    return this.ix(this.ow(descriptor, index), descriptor.fh(index));
  };
  protoOf(TaggedDecoder).gj = function (descriptor, index, deserializer, previousValue) {
    var tmp = this.ow(descriptor, index);
    return TaggedDecoder$tagBlock(this, tmp, TaggedDecoder$TaggedDecoder$decodeSerializableElement$lambda(this, deserializer, previousValue));
  };
  protoOf(TaggedDecoder).ij = function (descriptor, index, deserializer, previousValue) {
    var tmp = this.ow(descriptor, index);
    return TaggedDecoder$tagBlock(this, tmp, TaggedDecoder$TaggedDecoder$decodeNullableSerializableElement$lambda(this, deserializer, previousValue));
  };
  protoOf(TaggedDecoder).tw = function () {
    return lastOrNull(this.rw_1);
  };
  protoOf(TaggedDecoder).jx = function (name) {
    this.rw_1.y(name);
  };
  protoOf(TaggedDecoder).kx = function () {
    var r = this.rw_1.i2(get_lastIndex_0(this.rw_1));
    this.sw_1 = true;
    return r;
  };
  function get_NULL() {
    _init_properties_Tuples_kt__dz0qyd();
    return NULL;
  }
  var NULL;
  function MapEntrySerializer$MapEntry(key, value) {
    this.lx_1 = key;
    this.mx_1 = value;
  }
  protoOf(MapEntrySerializer$MapEntry).z1 = function () {
    return this.lx_1;
  };
  protoOf(MapEntrySerializer$MapEntry).a2 = function () {
    return this.mx_1;
  };
  protoOf(MapEntrySerializer$MapEntry).toString = function () {
    return 'MapEntry(' + 'key=' + toString_0(this.lx_1) + ', ' + 'value=' + toString_0(this.mx_1) + ')';
  };
  protoOf(MapEntrySerializer$MapEntry).hashCode = function () {
    var result = this.lx_1 == null ? 0 : hashCode(this.lx_1);
    result = imul(result, 31) + (this.mx_1 == null ? 0 : hashCode(this.mx_1)) | 0;
    return result;
  };
  protoOf(MapEntrySerializer$MapEntry).equals = function (other) {
    if (this === other)
      return true;
    if (!(other instanceof MapEntrySerializer$MapEntry))
      return false;
    if (!equals(this.lx_1, other.lx_1))
      return false;
    if (!equals(this.mx_1, other.mx_1))
      return false;
    return true;
  };
  function MapEntrySerializer$MapEntrySerializer$descriptor$lambda($keySerializer, $valueSerializer) {
    return function ($this$buildSerialDescriptor) {
      $this$buildSerialDescriptor.dg('key', $keySerializer.sf());
      $this$buildSerialDescriptor.dg('value', $valueSerializer.sf());
      return Unit$instance;
    };
  }
  function MapEntrySerializer_0(keySerializer, valueSerializer) {
    KeyValueSerializer.call(this, keySerializer, valueSerializer);
    var tmp = StructureKind$MAP$getInstance();
    this.px_1 = buildSerialDescriptor('kotlin.collections.Map.Entry', tmp, [], MapEntrySerializer$MapEntrySerializer$descriptor$lambda(keySerializer, valueSerializer));
  }
  protoOf(MapEntrySerializer_0).sf = function () {
    return this.px_1;
  };
  protoOf(MapEntrySerializer_0).qx = function (_this__u8e3s4) {
    return _this__u8e3s4.z1();
  };
  protoOf(MapEntrySerializer_0).rx = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.qx(isInterface(tmp, Map$Entry) ? tmp : THROW_CCE());
  };
  protoOf(MapEntrySerializer_0).sx = function (_this__u8e3s4) {
    return _this__u8e3s4.a2();
  };
  protoOf(MapEntrySerializer_0).tx = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.sx(isInterface(tmp, Map$Entry) ? tmp : THROW_CCE());
  };
  protoOf(MapEntrySerializer_0).ux = function (key, value) {
    return new MapEntrySerializer$MapEntry(key, value);
  };
  function PairSerializer$PairSerializer$descriptor$lambda($keySerializer, $valueSerializer) {
    return function ($this$buildClassSerialDescriptor) {
      $this$buildClassSerialDescriptor.dg('first', $keySerializer.sf());
      $this$buildClassSerialDescriptor.dg('second', $valueSerializer.sf());
      return Unit$instance;
    };
  }
  function PairSerializer_0(keySerializer, valueSerializer) {
    KeyValueSerializer.call(this, keySerializer, valueSerializer);
    this.ay_1 = buildClassSerialDescriptor('kotlin.Pair', [], PairSerializer$PairSerializer$descriptor$lambda(keySerializer, valueSerializer));
  }
  protoOf(PairSerializer_0).sf = function () {
    return this.ay_1;
  };
  protoOf(PairSerializer_0).by = function (_this__u8e3s4) {
    return _this__u8e3s4.va_1;
  };
  protoOf(PairSerializer_0).rx = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.by(tmp instanceof Pair ? tmp : THROW_CCE());
  };
  protoOf(PairSerializer_0).cy = function (_this__u8e3s4) {
    return _this__u8e3s4.wa_1;
  };
  protoOf(PairSerializer_0).tx = function (_this__u8e3s4) {
    var tmp = ensureNotNull(_this__u8e3s4);
    return this.cy(tmp instanceof Pair ? tmp : THROW_CCE());
  };
  protoOf(PairSerializer_0).ux = function (key, value) {
    return to(key, value);
  };
  function TripleSerializer$decodeSequentially($this, composite) {
    var a = composite.hj($this.gy_1, 0, $this.dy_1);
    var b = composite.hj($this.gy_1, 1, $this.ey_1);
    var c = composite.hj($this.gy_1, 2, $this.fy_1);
    composite.vi($this.gy_1);
    return new Triple(a, b, c);
  }
  function TripleSerializer$decodeStructure($this, composite) {
    var a = get_NULL();
    var b = get_NULL();
    var c = get_NULL();
    mainLoop: while (true) {
      var index = composite.lj($this.gy_1);
      switch (index) {
        case -1:
          break mainLoop;
        case 0:
          a = composite.hj($this.gy_1, 0, $this.dy_1);
          break;
        case 1:
          b = composite.hj($this.gy_1, 1, $this.ey_1);
          break;
        case 2:
          c = composite.hj($this.gy_1, 2, $this.fy_1);
          break;
        default:
          throw SerializationException$SerializationException_init_$Create$_0('Unexpected index ' + index);
      }
    }
    composite.vi($this.gy_1);
    if (a === get_NULL())
      throw SerializationException$SerializationException_init_$Create$_0("Element 'first' is missing");
    if (b === get_NULL())
      throw SerializationException$SerializationException_init_$Create$_0("Element 'second' is missing");
    if (c === get_NULL())
      throw SerializationException$SerializationException_init_$Create$_0("Element 'third' is missing");
    return new Triple(a, b, c);
  }
  function TripleSerializer$TripleSerializer$descriptor$lambda(this$0) {
    return function ($this$buildClassSerialDescriptor) {
      $this$buildClassSerialDescriptor.dg('first', this$0.dy_1.sf());
      $this$buildClassSerialDescriptor.dg('second', this$0.ey_1.sf());
      $this$buildClassSerialDescriptor.dg('third', this$0.fy_1.sf());
      return Unit$instance;
    };
  }
  function TripleSerializer_0(aSerializer, bSerializer, cSerializer) {
    this.dy_1 = aSerializer;
    this.ey_1 = bSerializer;
    this.fy_1 = cSerializer;
    this.gy_1 = buildClassSerialDescriptor('kotlin.Triple', [], TripleSerializer$TripleSerializer$descriptor$lambda(this));
  }
  protoOf(TripleSerializer_0).sf = function () {
    return this.gy_1;
  };
  protoOf(TripleSerializer_0).hy = function (encoder, value) {
    var structuredEncoder = encoder.ui(this.gy_1);
    structuredEncoder.lk(this.gy_1, 0, this.dy_1, value.wd_1);
    structuredEncoder.lk(this.gy_1, 1, this.ey_1, value.xd_1);
    structuredEncoder.lk(this.gy_1, 2, this.fy_1, value.yd_1);
    structuredEncoder.vi(this.gy_1);
  };
  protoOf(TripleSerializer_0).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.hy(encoder, tmp instanceof Triple ? tmp : THROW_CCE());
  };
  protoOf(TripleSerializer_0).uf = function (decoder) {
    var composite = decoder.ui(this.gy_1);
    if (composite.kj()) {
      return TripleSerializer$decodeSequentially(this, composite);
    }
    return TripleSerializer$decodeStructure(this, composite);
  };
  function KeyValueSerializer(keySerializer, valueSerializer) {
    this.vx_1 = keySerializer;
    this.wx_1 = valueSerializer;
  }
  protoOf(KeyValueSerializer).xx = function (encoder, value) {
    var structuredEncoder = encoder.ui(this.sf());
    structuredEncoder.lk(this.sf(), 0, this.vx_1, this.rx(value));
    structuredEncoder.lk(this.sf(), 1, this.wx_1, this.tx(value));
    structuredEncoder.vi(this.sf());
  };
  protoOf(KeyValueSerializer).tf = function (encoder, value) {
    return this.xx(encoder, value);
  };
  protoOf(KeyValueSerializer).uf = function (decoder) {
    // Inline function 'kotlinx.serialization.encoding.decodeStructure' call
    var descriptor = this.sf();
    var composite = decoder.ui(descriptor);
    var tmp$ret$1;
    $l$block: {
      if (composite.kj()) {
        var key = composite.hj(this.sf(), 0, this.vx_1);
        var value = composite.hj(this.sf(), 1, this.wx_1);
        tmp$ret$1 = this.ux(key, value);
        break $l$block;
      }
      var key_0 = get_NULL();
      var value_0 = get_NULL();
      mainLoop: while (true) {
        var idx = composite.lj(this.sf());
        switch (idx) {
          case -1:
            break mainLoop;
          case 0:
            key_0 = composite.hj(this.sf(), 0, this.vx_1);
            break;
          case 1:
            value_0 = composite.hj(this.sf(), 1, this.wx_1);
            break;
          default:
            throw SerializationException$SerializationException_init_$Create$_0('Invalid index: ' + idx);
        }
      }
      if (key_0 === get_NULL())
        throw SerializationException$SerializationException_init_$Create$_0("Element 'key' is missing");
      if (value_0 === get_NULL())
        throw SerializationException$SerializationException_init_$Create$_0("Element 'value' is missing");
      tmp$ret$1 = this.ux(key_0, value_0);
    }
    var result = tmp$ret$1;
    composite.vi(descriptor);
    return result;
  };
  var properties_initialized_Tuples_kt_3vs7ar;
  function _init_properties_Tuples_kt__dz0qyd() {
    var state = properties_initialized_Tuples_kt_3vs7ar;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_Tuples_kt_3vs7ar = 0;
    try {
      NULL = new Object();
    } catch ($p) {
      var reason = $p;
      properties_initialized_Tuples_kt_3vs7ar = 2;
      staticInitializationFailure(reason);
    }
  }
  var UIntSerializer$instance;
  function UIntSerializer$getInstance() {
    if (UIntSerializer$instance == null)
      new UIntSerializer();
    return UIntSerializer$instance;
  }
  function UIntSerializer() {
    UIntSerializer$instance = this;
    this.iy_1 = InlinePrimitiveDescriptor('kotlin.UInt', serializer_5(IntCompanionObject$instance));
  }
  protoOf(UIntSerializer).sf = function () {
    return this.iy_1;
  };
  protoOf(UIntSerializer).jy = function (encoder, value) {
    var tmp = encoder.ak(this.iy_1);
    // Inline function 'kotlin.UInt.toInt' call
    var tmp$ret$0 = UInt$__get_data__impl__yvdep0(value);
    tmp.tj(tmp$ret$0);
  };
  protoOf(UIntSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.jy(encoder, tmp instanceof UInt ? tmp.se_1 : THROW_CCE());
  };
  protoOf(UIntSerializer).ky = function (decoder) {
    // Inline function 'kotlin.toUInt' call
    var this_0 = decoder.ri(this.iy_1).ki();
    return UInt$__init__impl__unqkj9(this_0);
  };
  protoOf(UIntSerializer).uf = function (decoder) {
    return new UInt(this.ky(decoder));
  };
  var ULongSerializer$instance;
  function ULongSerializer$getInstance() {
    if (ULongSerializer$instance == null)
      new ULongSerializer();
    return ULongSerializer$instance;
  }
  function ULongSerializer() {
    ULongSerializer$instance = this;
    this.ly_1 = InlinePrimitiveDescriptor('kotlin.ULong', serializer_6(Long$Companion$getInstance()));
  }
  protoOf(ULongSerializer).sf = function () {
    return this.ly_1;
  };
  protoOf(ULongSerializer).my = function (encoder, value) {
    var tmp = encoder.ak(this.ly_1);
    // Inline function 'kotlin.ULong.toLong' call
    var tmp$ret$0 = ULong$__get_data__impl__cmi1vp(value);
    tmp.uj(tmp$ret$0);
  };
  protoOf(ULongSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.my(encoder, tmp instanceof ULong ? tmp.cf_1 : THROW_CCE());
  };
  protoOf(ULongSerializer).ny = function (decoder) {
    // Inline function 'kotlin.toULong' call
    var this_0 = decoder.ri(this.ly_1).li();
    return ULong$__init__impl__fjierw(this_0);
  };
  protoOf(ULongSerializer).uf = function (decoder) {
    return new ULong(this.ny(decoder));
  };
  var UByteSerializer$instance;
  function UByteSerializer$getInstance() {
    if (UByteSerializer$instance == null)
      new UByteSerializer();
    return UByteSerializer$instance;
  }
  function UByteSerializer() {
    UByteSerializer$instance = this;
    this.oy_1 = InlinePrimitiveDescriptor('kotlin.UByte', serializer_7(ByteCompanionObject$instance));
  }
  protoOf(UByteSerializer).sf = function () {
    return this.oy_1;
  };
  protoOf(UByteSerializer).py = function (encoder, value) {
    var tmp = encoder.ak(this.oy_1);
    // Inline function 'kotlin.UByte.toByte' call
    var tmp$ret$0 = UByte$__get_data__impl__8eji49(value);
    tmp.rj(tmp$ret$0);
  };
  protoOf(UByteSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.py(encoder, tmp instanceof UByte ? tmp.ie_1 : THROW_CCE());
  };
  protoOf(UByteSerializer).qy = function (decoder) {
    // Inline function 'kotlin.toUByte' call
    var this_0 = decoder.ri(this.oy_1).ii();
    return UByte$__init__impl__jlrdug(this_0);
  };
  protoOf(UByteSerializer).uf = function (decoder) {
    return new UByte(this.qy(decoder));
  };
  var UShortSerializer$instance;
  function UShortSerializer$getInstance() {
    if (UShortSerializer$instance == null)
      new UShortSerializer();
    return UShortSerializer$instance;
  }
  function UShortSerializer() {
    UShortSerializer$instance = this;
    this.ry_1 = InlinePrimitiveDescriptor('kotlin.UShort', serializer_8(ShortCompanionObject$instance));
  }
  protoOf(UShortSerializer).sf = function () {
    return this.ry_1;
  };
  protoOf(UShortSerializer).sy = function (encoder, value) {
    var tmp = encoder.ak(this.ry_1);
    // Inline function 'kotlin.UShort.toShort' call
    var tmp$ret$0 = UShort$__get_data__impl__lsr6bz(value);
    tmp.sj(tmp$ret$0);
  };
  protoOf(UShortSerializer).tf = function (encoder, value) {
    var tmp = ensureNotNull(value);
    return this.sy(encoder, tmp instanceof UShort ? tmp.mf_1 : THROW_CCE());
  };
  protoOf(UShortSerializer).ty = function (decoder) {
    // Inline function 'kotlin.toUShort' call
    var this_0 = decoder.ri(this.ry_1).ji();
    return UShort$__init__impl__7pn4oy(this_0);
  };
  protoOf(UShortSerializer).uf = function (decoder) {
    return new UShort(this.ty(decoder));
  };
  function get_EmptySerializersModuleLegacyJs() {
    _init_properties_SerializersModule_kt__u78ha3();
    return EmptySerializersModule;
  }
  var EmptySerializersModule;
  function SerializersModule() {
  }
  protoOf(SerializersModule).pg = function (kClass, typeArgumentsSerializers, $super) {
    typeArgumentsSerializers = typeArgumentsSerializers === VOID ? emptyList() : typeArgumentsSerializers;
    return $super === VOID ? this.qg(kClass, typeArgumentsSerializers) : $super.qg.call(this, kClass, typeArgumentsSerializers);
  };
  function SerialModuleImpl(class2ContextualFactory, polyBase2Serializers, polyBase2DefaultSerializerProvider, polyBase2NamedSerializers, polyBase2DefaultDeserializerProvider, hasInterfaceContextualSerializers) {
    SerializersModule.call(this);
    this.vy_1 = class2ContextualFactory;
    this.wy_1 = polyBase2Serializers;
    this.xy_1 = polyBase2DefaultSerializerProvider;
    this.yy_1 = polyBase2NamedSerializers;
    this.zy_1 = polyBase2DefaultDeserializerProvider;
    this.az_1 = hasInterfaceContextualSerializers;
  }
  protoOf(SerialModuleImpl).og = function () {
    return this.az_1;
  };
  protoOf(SerialModuleImpl).tk = function (baseClass, value) {
    if (!baseClass.k8(value))
      return null;
    var tmp0_safe_receiver = this.wy_1.d2(baseClass);
    var tmp = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.d2(getKClassFromExpression(value));
    var registered = !(tmp == null) && isInterface(tmp, SerializationStrategy) ? tmp : null;
    if (!(registered == null))
      return registered;
    var tmp_0 = this.xy_1.d2(baseClass);
    var tmp1_safe_receiver = !(tmp_0 == null) && typeof tmp_0 === 'function' ? tmp_0 : null;
    return tmp1_safe_receiver == null ? null : tmp1_safe_receiver(value);
  };
  protoOf(SerialModuleImpl).sk = function (baseClass, serializedClassName) {
    var tmp0_safe_receiver = this.yy_1.d2(baseClass);
    var tmp;
    if (tmp0_safe_receiver == null) {
      tmp = null;
    } else {
      // Inline function 'kotlin.collections.get' call
      tmp = (isInterface(tmp0_safe_receiver, KtMap) ? tmp0_safe_receiver : THROW_CCE()).d2(serializedClassName);
    }
    var tmp_0 = tmp;
    var registered = !(tmp_0 == null) && isInterface(tmp_0, KSerializer) ? tmp_0 : null;
    if (!(registered == null))
      return registered;
    var tmp_1 = this.zy_1.d2(baseClass);
    var tmp1_safe_receiver = !(tmp_1 == null) && typeof tmp_1 === 'function' ? tmp_1 : null;
    return tmp1_safe_receiver == null ? null : tmp1_safe_receiver(serializedClassName);
  };
  protoOf(SerialModuleImpl).qg = function (kClass, typeArgumentsSerializers) {
    var tmp0_safe_receiver = this.vy_1.d2(kClass);
    var tmp = tmp0_safe_receiver == null ? null : tmp0_safe_receiver.bz(typeArgumentsSerializers);
    return tmp == null || isInterface(tmp, KSerializer) ? tmp : null;
  };
  protoOf(SerialModuleImpl).uy = function (collector) {
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s = this.vy_1.g2().t();
    while (_iterator__ex2g4s.u()) {
      var element = _iterator__ex2g4s.v();
      // Inline function 'kotlin.collections.component1' call
      var kclass = element.z1();
      // Inline function 'kotlin.collections.component2' call
      var serial = element.a2();
      if (serial instanceof ContextualProvider$Argless) {
        var tmp = isInterface(kclass, KClass) ? kclass : THROW_CCE();
        var tmp_0 = serial.ez_1;
        collector.fz(tmp, isInterface(tmp_0, KSerializer) ? tmp_0 : THROW_CCE());
      } else {
        if (serial instanceof ContextualProvider$WithTypeArguments) {
          collector.dz(kclass, serial.cz_1);
        } else {
          noWhenBranchMatchedException();
        }
      }
    }
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s_0 = this.wy_1.g2().t();
    while (_iterator__ex2g4s_0.u()) {
      var element_0 = _iterator__ex2g4s_0.v();
      // Inline function 'kotlin.collections.component1' call
      var baseClass = element_0.z1();
      // Inline function 'kotlin.collections.component2' call
      var classMap = element_0.a2();
      // Inline function 'kotlin.collections.forEach' call
      // Inline function 'kotlin.collections.iterator' call
      var _iterator__ex2g4s_1 = classMap.g2().t();
      while (_iterator__ex2g4s_1.u()) {
        var element_1 = _iterator__ex2g4s_1.v();
        // Inline function 'kotlin.collections.component1' call
        var actualClass = element_1.z1();
        // Inline function 'kotlin.collections.component2' call
        var serializer = element_1.a2();
        var tmp_1 = isInterface(baseClass, KClass) ? baseClass : THROW_CCE();
        var tmp_2 = isInterface(actualClass, KClass) ? actualClass : THROW_CCE();
        // Inline function 'kotlinx.serialization.internal.cast' call
        var tmp$ret$15 = isInterface(serializer, KSerializer) ? serializer : THROW_CCE();
        collector.gz(tmp_1, tmp_2, tmp$ret$15);
      }
    }
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s_2 = this.xy_1.g2().t();
    while (_iterator__ex2g4s_2.u()) {
      var element_2 = _iterator__ex2g4s_2.v();
      // Inline function 'kotlin.collections.component1' call
      var baseClass_0 = element_2.z1();
      // Inline function 'kotlin.collections.component2' call
      var provider = element_2.a2();
      var tmp_3 = isInterface(baseClass_0, KClass) ? baseClass_0 : THROW_CCE();
      collector.hz(tmp_3, typeof provider === 'function' ? provider : THROW_CCE());
    }
    // Inline function 'kotlin.collections.forEach' call
    // Inline function 'kotlin.collections.iterator' call
    var _iterator__ex2g4s_3 = this.zy_1.g2().t();
    while (_iterator__ex2g4s_3.u()) {
      var element_3 = _iterator__ex2g4s_3.v();
      // Inline function 'kotlin.collections.component1' call
      var baseClass_1 = element_3.z1();
      // Inline function 'kotlin.collections.component2' call
      var provider_0 = element_3.a2();
      var tmp_4 = isInterface(baseClass_1, KClass) ? baseClass_1 : THROW_CCE();
      collector.iz(tmp_4, typeof provider_0 === 'function' ? provider_0 : THROW_CCE());
    }
  };
  function ContextualProvider$Argless() {
  }
  function ContextualProvider$WithTypeArguments() {
  }
  function ContextualProvider() {
  }
  var properties_initialized_SerializersModule_kt_fjigjn;
  function _init_properties_SerializersModule_kt__u78ha3() {
    var state = properties_initialized_SerializersModule_kt_fjigjn;
    if (!state)
      return Unit$instance;
    if (state === 2)
      staticInitializationFailureWithClassName();
    properties_initialized_SerializersModule_kt_fjigjn = 0;
    try {
      EmptySerializersModule = new SerialModuleImpl(emptyMap(), emptyMap(), emptyMap(), emptyMap(), emptyMap(), false);
    } catch ($p) {
      var reason = $p;
      properties_initialized_SerializersModule_kt_fjigjn = 2;
      staticInitializationFailure(reason);
    }
  }
  function EmptySerializersModule_0() {
    return get_EmptySerializersModuleLegacyJs();
  }
  function SerializersModuleCollector$SerializersModuleCollector$contextual$lambda($serializer) {
    return function (it) {
      return $serializer;
    };
  }
  function SerializersModuleCollector() {
  }
  function SerializableWith(serializer) {
    this.jz_1 = serializer;
  }
  protoOf(SerializableWith).equals = function (other) {
    if (!(other instanceof SerializableWith))
      return false;
    var tmp = ensureNotNull(other);
    var tmp0_other_with_cast = tmp instanceof SerializableWith ? tmp : THROW_CCE();
    if (!this.jz_1.equals(tmp0_other_with_cast.jz_1))
      return false;
    return true;
  };
  protoOf(SerializableWith).hashCode = function () {
    return imul(getStringHashCode('serializer'), 127) ^ this.jz_1.hashCode();
  };
  protoOf(SerializableWith).toString = function () {
    return '@kotlinx.serialization.SerializableWith(' + 'serializer=' + toString(this.jz_1) + ')';
  };
  function createCache(factory) {
    return new createCache$1(factory);
  }
  function isInterface_0(_this__u8e3s4) {
    return get_isInterfaceHack(_this__u8e3s4);
  }
  function createParametrizedCache(factory) {
    return new createParametrizedCache$1(factory);
  }
  function getChecked(_this__u8e3s4, index) {
    if (!(0 <= index ? index <= (_this__u8e3s4.length - 1 | 0) : false))
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$('Index ' + index + ' out of bounds ' + get_indices(_this__u8e3s4).toString());
    return _this__u8e3s4[index];
  }
  function getChecked_0(_this__u8e3s4, index) {
    if (!(0 <= index ? index <= (_this__u8e3s4.length - 1 | 0) : false))
      throw IndexOutOfBoundsException$IndexOutOfBoundsException_init_$Create$('Index ' + index + ' out of bounds ' + get_indices_0(_this__u8e3s4).toString());
    return _this__u8e3s4[index];
  }
  function initBuiltins() {
    return mapOf([to(PrimitiveClasses$getInstance().c9(), serializer_0(StringCompanionObject$instance)), to(getKClass(Char), serializer_9(Char$Companion$getInstance())), to(PrimitiveClasses$getInstance().f9(), CharArraySerializer()), to(PrimitiveClasses$getInstance().a9(), serializer_10(DoubleCompanionObject$instance)), to(PrimitiveClasses$getInstance().m9(), DoubleArraySerializer()), to(PrimitiveClasses$getInstance().z8(), serializer_11(FloatCompanionObject$instance)), to(PrimitiveClasses$getInstance().l9(), FloatArraySerializer()), to(PrimitiveClasses$getInstance().y8(), serializer_6(Long$Companion$getInstance())), to(PrimitiveClasses$getInstance().k9(), LongArraySerializer()), to(getKClass(ULong), serializer_2(ULong$Companion$getInstance())), to(getKClass(ULongArray), ULongArraySerializer()), to(PrimitiveClasses$getInstance().x8(), serializer_5(IntCompanionObject$instance)), to(PrimitiveClasses$getInstance().i9(), IntArraySerializer()), to(getKClass(UInt), serializer_1(UInt$Companion$getInstance())), to(getKClass(UIntArray), UIntArraySerializer()), to(PrimitiveClasses$getInstance().w8(), serializer_8(ShortCompanionObject$instance)), to(PrimitiveClasses$getInstance().h9(), ShortArraySerializer()), to(getKClass(UShort), serializer_4(UShort$Companion$getInstance())), to(getKClass(UShortArray), UShortArraySerializer()), to(PrimitiveClasses$getInstance().v8(), serializer_7(ByteCompanionObject$instance)), to(PrimitiveClasses$getInstance().g9(), ByteArraySerializer()), to(getKClass(UByte), serializer_3(UByte$Companion$getInstance())), to(getKClass(UByteArray), UByteArraySerializer()), to(PrimitiveClasses$getInstance().u8(), serializer_12(BooleanCompanionObject$instance)), to(PrimitiveClasses$getInstance().e9(), BooleanArraySerializer()), to(getKClass(Unit), serializer_13(Unit$instance)), to(PrimitiveClasses$getInstance().t8(), NothingSerializer()), to(getKClass(Duration), serializer_14(Duration$Companion$getInstance())), to(getKClass(Instant), serializer_15(Instant$Companion$getInstance())), to(getKClass(Uuid), serializer_16(Uuid$Companion$getInstance()))]);
  }
  function get_isInterfaceHack(_this__u8e3s4) {
    if (_this__u8e3s4 === PrimitiveClasses$getInstance().t8())
      return false;
    // Inline function 'kotlin.js.asDynamic' call
    var tmp0_safe_receiver = get_js(_this__u8e3s4).$metadata$;
    return (tmp0_safe_receiver == null ? null : tmp0_safe_receiver.kind) == 'interface';
  }
  function compiledSerializerImpl(_this__u8e3s4) {
    var tmp0_elvis_lhs = constructSerializerForGivenTypeArgs(_this__u8e3s4, []);
    var tmp;
    if (tmp0_elvis_lhs == null) {
      var tmp_0;
      if (_this__u8e3s4 === PrimitiveClasses$getInstance().t8()) {
        tmp_0 = NothingSerializer$getInstance();
      } else {
        // Inline function 'kotlin.js.asDynamic' call
        var tmp1_safe_receiver = get_js(_this__u8e3s4).Companion;
        tmp_0 = tmp1_safe_receiver == null ? null : tmp1_safe_receiver.serializer();
      }
      var tmp_1 = tmp_0;
      tmp = !(tmp_1 == null) && isInterface(tmp_1, KSerializer) ? tmp_1 : null;
    } else {
      tmp = tmp0_elvis_lhs;
    }
    return tmp;
  }
  function platformSpecificSerializerNotRegistered(_this__u8e3s4) {
    throw SerializationException$SerializationException_init_$Create$_0(notRegisteredMessage(_this__u8e3s4) + 'To get enum serializer on Kotlin/JS, it should be annotated with @Serializable annotation.');
  }
  function isReferenceArray(rootClass) {
    return rootClass.equals(PrimitiveClasses$getInstance().b9());
  }
  function constructSerializerForGivenTypeArgs(_this__u8e3s4, args) {
    var tmp;
    try {
      // Inline function 'kotlin.reflect.findAssociatedObject' call
      var assocObject = findAssociatedObject(_this__u8e3s4, getKClass(SerializableWith));
      var tmp_0;
      if (!(assocObject == null) && isInterface(assocObject, KSerializer)) {
        tmp_0 = isInterface(assocObject, KSerializer) ? assocObject : THROW_CCE();
      } else {
        if (!(assocObject == null) && isInterface(assocObject, SerializerFactory)) {
          var tmp_1 = assocObject.fr(args.slice());
          tmp_0 = isInterface(tmp_1, KSerializer) ? tmp_1 : THROW_CCE();
        } else {
          tmp_0 = null;
        }
      }
      tmp = tmp_0;
    } catch ($p) {
      var e = $p;
      tmp = null;
    }
    return tmp;
  }
  function toNativeArrayImpl(_this__u8e3s4, eClass) {
    // Inline function 'kotlin.collections.toTypedArray' call
    return copyToArray(_this__u8e3s4);
  }
  function estimateCapacityForHashMap(requiredCapacity) {
    return requiredCapacity;
  }
  function createCache$1($factory) {
    this.kz_1 = $factory;
  }
  protoOf(createCache$1).rg = function (key) {
    return this.kz_1(key);
  };
  function createParametrizedCache$1($factory) {
    this.lz_1 = $factory;
  }
  protoOf(createParametrizedCache$1).sg = function (key, types) {
    // Inline function 'kotlin.runCatching' call
    var tmp;
    try {
      // Inline function 'kotlin.Result$Companion.success' call
      var value = this.lz_1(key, types);
      tmp = Result$__init__impl__6qmjmw(value);
    } catch ($p) {
      var tmp_0;
      if ($p instanceof Error) {
        var e = $p;
        // Inline function 'kotlin.Result$Companion.failure' call
        tmp_0 = Result$__init__impl__6qmjmw(createFailure(e));
      } else {
        throw $p;
      }
      tmp = tmp_0;
    }
    return tmp;
  };
  //region block: post-declaration
  protoOf(SerialDescriptorImpl).tg = get_isNullable;
  protoOf(SerialDescriptorImpl).zg = get_isInline;
  protoOf(AbstractDecoder).hj = decodeSerializableElement$default;
  protoOf(AbstractDecoder).ti = decodeSerializableValue;
  protoOf(AbstractDecoder).kj = decodeSequentially;
  protoOf(AbstractDecoder).mj = decodeCollectionSize;
  protoOf(AbstractEncoder).pk = encodeNotNullMark;
  protoOf(AbstractEncoder).qk = beginCollection;
  protoOf(AbstractEncoder).mk = encodeSerializableValue;
  protoOf(AbstractEncoder).ok = encodeNullableSerializableValue;
  protoOf(AbstractEncoder).rk = shouldEncodeElementDefault;
  protoOf(ListLikeDescriptor).tg = get_isNullable;
  protoOf(ListLikeDescriptor).zg = get_isInline;
  protoOf(ListLikeDescriptor).bh = get_annotations;
  protoOf(MapLikeDescriptor).tg = get_isNullable;
  protoOf(MapLikeDescriptor).zg = get_isInline;
  protoOf(MapLikeDescriptor).bh = get_annotations;
  protoOf(PluginGeneratedSerialDescriptor).tg = get_isNullable;
  protoOf(PluginGeneratedSerialDescriptor).zg = get_isInline;
  protoOf(InlinePrimitiveDescriptor$1).tq = typeParametersSerializers;
  protoOf(NothingSerialDescriptor).tg = get_isNullable;
  protoOf(NothingSerialDescriptor).zg = get_isInline;
  protoOf(NothingSerialDescriptor).bh = get_annotations;
  protoOf(PrimitiveSerialDescriptor_0).tg = get_isNullable;
  protoOf(PrimitiveSerialDescriptor_0).zg = get_isInline;
  protoOf(PrimitiveSerialDescriptor_0).bh = get_annotations;
  protoOf(TaggedDecoder).hj = decodeSerializableElement$default;
  protoOf(TaggedDecoder).ti = decodeSerializableValue;
  protoOf(TaggedDecoder).kj = decodeSequentially;
  protoOf(TaggedDecoder).mj = decodeCollectionSize;
  //endregion
  //region block: init
  properties_initialized_SerializersCache_kt_q8kf25 = 1;
  AbstractDecoder$static_init_state = 1;
  ElementMarker$static_init_state = 1;
  properties_initialized_Platform_common_kt_i7q4ty = 1;
  properties_initialized_PluginHelperInterfaces_kt_ap8in1 = 1;
  properties_initialized_Primitives_kt_6dpii6 = 1;
  NamedValueDecoder$static_init_state = 1;
  TaggedDecoder$static_init_state = 1;
  properties_initialized_Tuples_kt_3vs7ar = 1;
  properties_initialized_SerializersModule_kt_fjigjn = 1;
  //endregion
  //region block: exports
  _.$_$ = _.$_$ || {};
  _.$_$.a = PolymorphicKind$SEALED$getInstance;
  _.$_$.b = PrimitiveKind$STRING$getInstance;
  _.$_$.c = SerialKind$CONTEXTUAL$getInstance;
  _.$_$.d = SerialKind$ENUM$getInstance;
  _.$_$.e = StructureKind$CLASS$getInstance;
  _.$_$.f = StructureKind$LIST$getInstance;
  _.$_$.g = StructureKind$MAP$getInstance;
  _.$_$.h = StructureKind$OBJECT$getInstance;
  _.$_$.i = BooleanSerializer$getInstance;
  _.$_$.j = IntSerializer$getInstance;
  _.$_$.k = LongSerializer$getInstance;
  _.$_$.l = StringSerializer$getInstance;
  _.$_$.m = AbstractDecoder$static_init;
  _.$_$.n = NamedValueDecoder$static_init;
  _.$_$.o = SerializationException$SerializationException_init_$Init$_0;
  _.$_$.p = SerializationException$SerializationException_init_$Create$_0;
  _.$_$.q = UnknownFieldException$UnknownFieldException_init_$Create$;
  _.$_$.r = ListSerializer;
  _.$_$.s = MapSerializer;
  _.$_$.t = get_nullable;
  _.$_$.u = serializer_0;
  _.$_$.v = serializer_4;
  _.$_$.w = serializer_1;
  _.$_$.x = serializer_3;
  _.$_$.y = serializer_2;
  _.$_$.z = PolymorphicKind;
  _.$_$.a1 = PrimitiveKind;
  _.$_$.b1 = PrimitiveSerialDescriptor;
  _.$_$.c1 = get_annotations;
  _.$_$.d1 = get_isInline;
  _.$_$.e1 = get_isNullable;
  _.$_$.f1 = SerialDescriptor;
  _.$_$.g1 = SerialKind$ENUM;
  _.$_$.h1 = buildSerialDescriptor;
  _.$_$.i1 = getContextualDescriptor;
  _.$_$.j1 = AbstractDecoder;
  _.$_$.k1 = AbstractEncoder;
  _.$_$.l1 = CompositeDecoder;
  _.$_$.m1 = CompositeEncoder;
  _.$_$.n1 = Decoder;
  _.$_$.o1 = Encoder;
  _.$_$.p1 = AbstractPolymorphicSerializer;
  _.$_$.q1 = ArrayListSerializer;
  _.$_$.r1 = ElementMarker;
  _.$_$.s1 = typeParametersSerializers;
  _.$_$.t1 = GeneratedSerializer;
  _.$_$.u1 = InlinePrimitiveDescriptor;
  _.$_$.v1 = NamedValueDecoder;
  _.$_$.w1 = PluginGeneratedSerialDescriptor;
  _.$_$.x1 = SerializerFactory;
  _.$_$.y1 = createSimpleEnumSerializer;
  _.$_$.z1 = jsonCachedSerialNames;
  _.$_$.a2 = missingFieldExceptionWithNewMessage;
  _.$_$.b2 = throwMissingFieldException;
  _.$_$.c2 = EmptySerializersModule_0;
  _.$_$.d2 = contextual;
  _.$_$.e2 = SerializersModuleCollector;
  _.$_$.f2 = DeserializationStrategy;
  _.$_$.g2 = KSerializer;
  _.$_$.h2 = MissingFieldException;
  _.$_$.i2 = SerializableWith;
  _.$_$.j2 = SerializationException;
  _.$_$.k2 = SerializationStrategy;
  _.$_$.l2 = findPolymorphicSerializer_0;
  _.$_$.m2 = findPolymorphicSerializer;
  _.$_$.n2 = serializer;
  //endregion
  return _;
}));

//# sourceMappingURL=kotlinx-serialization-kotlinx-serialization-core.js.map
