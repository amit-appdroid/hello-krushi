

// var CropFields = [
//     {
//         marathi: "आंतरपिके",
//         fieldName: 'aantarPik'
//     },
//     {
//         marathi: "अन्नद्राव्य",
//         fieldName: 'annadravya'
//     },
//     {
//         marathi: "बीजप्रक्रिया",
//         fieldName: 'beejPrakriya'
//     },
//     {
//         marathi: "हवामान",
//         fieldName: "havaman"
//     },
//     {
//         marathi: "जाती",
//         fieldName: "jaati"
//     },
//     {
//         marathi: "जलसंधरन",
//         fieldName: "jalSandharan"
//     },
//     {
//         marathi: "जमीन",
//         fieldName: "jamin"
//     },
//     {
//         marathi: "जमिनीची तयारी",
//         fieldName: "jaminichiTayari"
//     },
//     {
//         marathi: "खट फवारणी",
//         fieldName: "khatFavarani"
//     },
//     {
//         marathi: "खत व्यवस्थापन",
//         fieldName: "khatVyavasthan"
//     },
//     {
//         marathi: "पाणी व्यवस्थापन",
//         fieldName: "paniVyavasthapan"
//     },
//     {
//         marathi: "पेरणीचे अंतर",
//         fieldName: "perniAntar"
//     },
//     {
//         marathi: "पेरणीची वेळ",
//         fieldName: "perniVel"
//     },
//     {
//         marathi: "तण नियंत्रण",
//         fieldName: "tanNiyantran"
//     },
//     {
//         marathi: "वेचणी व साठवण",
//         fieldName: "vechni"
//     }
// ];

// var CropManagementColl = {
//     aantarPik: '',
//     annadravya: '',
//     beejPrakriya: '',
//     cropName: '',
//     cropImage: '',
//     date: '',
//     havaman: '',
//     jaati: '',
//     jalSandharan: '',
//     jamin: '',
//     jaminichiTayari: '',
//     khatFavarani: '',
//     khatVyavasthan: '',
//     paniVyavasthapan: '',
//     perniAntar: '',
//     perniVel: '',
//     tanNiyantran: '',
//     vechni: '',
// };


// var ActiveFieldName = '';


// function renderDescriptions(active) {
//     Object.keys(CropManagementColl).forEach((name) => {
//         console.log(CropManagementColl[active]);
//         if (name === active) {
//             document.getElementById('addcropDescription').value = CropManagementColl[active];
//             return;
//         } else {
//             document.getElementById('addcropDescription').value = CropManagementColl[name];
//         }
//     });
//     console.log(CropManagementColl);
// }


// $(document).ready(function () {
//     console.log(CropFields);
//     $("#renderCropFieldNames").empty();
//     CropFields.forEach((category, index) => {
//         if (index === 0) {
//             ActiveFieldName = category.fieldName;
//             console.log(ActiveFieldName);
//         }
//         $("#renderCropFieldNames").append(`
//             <span id="category-${index}" onclick="clickToFilterCategory('${category.marathi}', ${index})" class=" badge ${index === 0 ? 'bg-success text-white' : 'bg-light text-dark'} filterproductbutton shadow-none mx-1">
//                 <span>${category.marathi}</span>
//             </span>
//         `);
//     })

// })



// function clickToFilterCategory(categoryName, index) {
//     CropManagementColl[ActiveFieldName] = document.getElementById('addcropDescription').value;
//     renderDescriptions(ActiveFieldName);
//     CropFields.forEach((category, INDEX) => {
//         if (category.marathi === categoryName) { 
//             ActiveFieldName = category.fieldName; 
//             document.getElementById(`category-${index}`).classList.add("bg-success", 'text-white');
//             document.getElementById(`category-${index}`).classList.remove("bg-light", 'text-dark');
//         } else {
//             document.getElementById(`category-${INDEX}`).classList.remove("bg-success", 'text-white');
//             document.getElementById(`category-${INDEX}`).classList.add("bg-light", 'text-dark');
//         }
//     });
// }






var CropFields = [
    { marathi: "आंतरपिके", fieldName: 'aantarPik' },
    { marathi: "अन्नद्राव्य", fieldName: 'annadravya' },
    { marathi: "बीजप्रक्रिया", fieldName: 'beejPrakriya' },
    { marathi: "हवामान", fieldName: "havaman" },
    { marathi: "जाती", fieldName: "jaati" },
    { marathi: "जलसंधरन", fieldName: "jalSandharan" },
    { marathi: "जमीन", fieldName: "jamin" },
    { marathi: "जमिनीची तयारी", fieldName: "jaminichiTayari" },
    { marathi: "खट फवारणी", fieldName: "khatFavarani" },
    { marathi: "खत व्यवस्थापन", fieldName: "khatVyavasthan" },
    { marathi: "पाणी व्यवस्थापन", fieldName: "paniVyavasthapan" },
    { marathi: "पेरणीचे अंतर", fieldName: "perniAntar" },
    { marathi: "पेरणीची वेळ", fieldName: "perniVel" },
    { marathi: "तण नियंत्रण", fieldName: "tanNiyantran" },
    { marathi: "वेचणी व साठवण", fieldName: "vechni" }
];

var CropManagementColl = {
    aantarPik: '',
    annadravya: '',
    beejPrakriya: '',
    cropName: '',
    cropImage: '',
    date: '',
    havaman: '',
    jaati: '',
    jalSandharan: '',
    jamin: '',
    jaminichiTayari: '',
    khatFavarani: '',
    khatVyavasthan: '',
    paniVyavasthapan: '',
    perniAntar: '',
    perniVel: '',
    tanNiyantran: '',
    vechni: '',
};


var OptionOfOrder = 'ADD';
var ActiveOrginalValue = '';
var ActiveFieldName = '';

function renderDescriptions(active, name) {

    if (OptionOfOrder === 'UPDATE') {
        document.getElementById('updatecropDescription').placeholder = name || 'Description';
        document.getElementById('updatecropDescription').value = CropManagementColl[active] || '';
    } else {
        document.getElementById('addcropDescription').placeholder = name || 'Description';
        document.getElementById('addcropDescription').value = CropManagementColl[active] || '';
    }
}

$(document).ready(function () {
    $("#renderCropFieldNames").empty();
    CropFields.forEach((category, index) => {
        if (index === 0) {
            ActiveFieldName = category.fieldName;
            ActiveOrginalValue = category.marathi;
        }
        $("#renderCropFieldNames").append(`
            <span id="category-${index}" onclick="clickToFilterCategory('${category.marathi}', ${index})" class="badge ${index === 0 ? 'bg-success text-white' : 'bg-light text-dark'} filterproductbutton shadow-none mx-1">
                <span>${category.marathi}</span>
            </span>
        `);
        $("#renderCropFieldNamesUpdate").append(`
            <span id="category-${index}-upd" onclick="clickToFilterCategoryUpd('${category.marathi}', ${index})" class="badge ${index === 0 ? 'bg-success text-white' : 'bg-light text-dark'} filterproductbutton shadow-none mx-1">
                <span>${category.marathi}</span>
            </span>
        `);
    });
    renderDescriptions(ActiveFieldName, ActiveOrginalValue);
});

function clickToFilterCategory(categoryName, index) {
    CropManagementColl[ActiveFieldName] = document.getElementById('addcropDescription').value;
    ActiveFieldName = CropFields[index].fieldName;
    ActiveOrginalValue = CropFields[index].marathi;
    renderDescriptions(ActiveFieldName, ActiveOrginalValue);

    CropFields.forEach((category, i) => {
        const element = document.getElementById(`category-${i}`);
        if (i === index) {
            element.classList.add("bg-success", 'text-white');
            element.classList.remove("bg-light", 'text-dark');
        } else {
            element.classList.remove("bg-success", 'text-white');
            element.classList.add("bg-light", 'text-dark');
        }
    });
}


function uploadCropImages(value, preview) {
    if (value === 'addCropImage') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("addCropImage");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(preview).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Crops/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(preview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a Logo file");
        }
    } else if (value === 'updateCropImage') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("updateCropImage");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(preview).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Crops/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(preview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image file");
            }
        } else {
            swal("Please upload a file");
        }
    }else if (value === 'addpestField') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("addpestField");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(preview).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Crops/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(preview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image file");
            }
        } else {
            swal("Please upload a file");
        }
    }
}


function clickToCreateTheCropManagement(btnid) {
    console.log(btnid);

    var Title = document.getElementById('addCropTitle');
    var Preview = document.getElementById('addCropPreview');

    $(`#${btnid}`).html('<i class="fas fa-spinner fa-spin fa-sm mx-1"></i> Creating..');

    let hasError = false;

    if (Title.value.trim() === '') {
        document.querySelector('.add-error-name').classList.remove('d-none');
        hasError = true;
        $(`#${btnid}`).html('Create');
    } else {
        document.querySelector('.add-error-name').classList.add('d-none');
    }

    if (Preview.src === ('' || 'https://static.thenounproject.com/png/1231030-200.png')) {
        document.querySelector('.add-error-image').classList.remove('d-none');
        hasError = true;
        $(`#${btnid}`).html('Create');
    } else {
        document.querySelector('.add-error-image').classList.add('d-none');
    }

    // If there's an error in title or image, stop execution
    if (hasError) {
        $(`#${btnid}`).html('Create');
        return;
    }

    if (!hasError) {
        CropManagementColl.cropName = Title.value.trim();
        CropManagementColl.cropImage = Preview.src;
        CropManagementColl.date = firebase.firestore.Timestamp.fromDate(new Date());

        CropManagementColl[ActiveFieldName] = document.getElementById('addcropDescription').value;

        console.log(CropManagementColl)

        let allDescriptionsFilled = true;
        for (let key in CropManagementColl) {
            if (CropManagementColl.hasOwnProperty(key)) {
                if (CropManagementColl[key] === '' && key !== 'cropName' && key !== 'cropImage' && key !== 'date') {
                    allDescriptionsFilled = false;
                    $(`#${btnid}`).html('Create');
                    document.querySelector('.add-error-desc').classList.remove('d-none');
                    const NameOfKey = CropFields ? CropFields.map((name) => {
                        if (name.fieldName === key) {
                            console.log(name.marathi);
                            return name.marathi;
                        }
                    }).join('') : '';
                    document.querySelector('.add-error-desc').innerHTML = `Please fill up the description for ${NameOfKey}`;
                    return; // Stop execution if an empty description is found
                }
            }
        }


        if (allDescriptionsFilled) {
            document.querySelector('.add-error-desc').classList.add('d-none');
            console.log(CropManagementColl);

            firebase.firestore().collection('CropManagement').add(CropManagementColl).then(() => {
                swal("Successfully..!", "Successfully data uplaoded..:-)", "success").then(() => {
                    $(`#${btnid}`).html('Create');
                    refreshTheObject();
                    $("#createcrop").modal('hide');
                    Title.value = '';
                    document.getElementById('addcropDescription').value = '';
                    Preview.src = 'https://static.thenounproject.com/png/1231030-200.png';
                    renderCropManagementColletion();
                });
            }).catch((error) => {
                swal("Opps :-)", error.message, "warning")
            })

        }
    }
}



function refreshTheObject() {
    CropManagementColl = {
        aantarPik: '',
        annadravya: '',
        beejPrakriya: '',
        cropName: '',
        cropImage: '',
        date: '',
        havaman: '',
        jaati: '',
        jalSandharan: '',
        jamin: '',
        jaminichiTayari: '',
        khatFavarani: '',
        khatVyavasthan: '',
        paniVyavasthapan: '',
        perniAntar: '',
        perniVel: '',
        tanNiyantran: '',
        vechni: '',
    }
}




var pagestatus = 0;
var paginationIndex = 0;
var tempcoll = [];
var orginalcollection = [];
var lastVisible;
var CropQuery = firebase.firestore().collection('CropManagement').orderBy('date', 'desc');

document.getElementById('NoProduct').classList.remove('d-none');
document.getElementById('renderCropData').classList.add('d-none');

function renderCropManagementColletion() {

    pagestatus = 0;
    paginationIndex = 0;
    tempcoll = [];
    orginalcollection = [];
    lastVisible = null;

    CropQuery = firebase.firestore().collection('CropManagement').orderBy('date', 'desc');

    CropQuery.limit(2).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcoll.push({
                id: doc.id,
                ...doc.data()
            })
        })
    }).then(() => {
        console.log(tempcoll.length)
        if (tempcoll.length > 0) {
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('renderCropData').classList.remove('d-none');
            orginalcollection[pagestatus] = tempcoll;
            $("#renderCropData").empty();        
            renderCropManagement(orginalcollection, pagestatus);

        } else {
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('renderCropData').classList.add('d-none');
        }
    })
};
renderCropManagementColletion();

function renderCropManagement(originalCollection, pageStatus) {
    // Clear previous content
    originalCollection[pageStatus].forEach((data) => {
        let tableData = '';

        // Iterate through each key in the data object
        Object.keys(data).forEach((key) => {

            if (key === 'id' || key === 'cropName' || key === 'cropImage' || key === 'date' ) {
                return;
            }
            if(key === 'aantarPik' || key === 'annadravya' || key === 'beejPrakriya'){
                const matchingField = CropFields.find(field => field.fieldName === key);
                const nameOfKey = matchingField ? matchingField.marathi : key;
    
                // Append the row to tableData
                tableData += `
                    <tr>
                        <th>${nameOfKey}</th>
                        <td>
                            <div class="desc-drone" >${data[key]}</div>
                        </td>
                    </tr>
                `;
            }
        });

        // Append the card HTML to the renderCropData element
        $("#renderCropData").append(`
            <div class="col-12 col-sm-12 col-lg-6 col-xl-6 col-md-6 p-1" id="cropmanage-${data.id}">
                <div class="card border-1 shadow-none rounded-0" style="width: 100%; height: 30rem;">
                    <div>
                        <button class="btn btn-sm m-1 btn-danger border-0 rounded-0 shadow-none" type="button" onclick="clickToDeleteCrop('${data.id}')" >
                            <i class="fas fa-trash fa-sm"></i> Delete
                        </button>
                        <button class="btn btn-sm m-1 btn-success border-0 rounded-0 shadow-none" type="button" onclick="clickToEditCrop('${data.id}')" >
                            <i class="fas fa-eye fa-sm"></i> Edit
                        </button>
                        <button class="btn btn-sm m-1 btn-warning border-0 rounded-0 shadow-none" type="button" onclick="clickToAddPest('${data.id}')" >
                            Add Pest
                        </button>
                        <button class="btn btn-sm m-1 btn-primary border-0 rounded-0 shadow-none" type="button" onclick="clickToViewPest('${data.id}')" >
                            View Pest
                        </button>
                    </div>
                    <div class="card-body">
                        <h3 class="text-center text-drone-title">${data.cropName}</h3>
                        <img src="${data.cropImage}" style="object-fit: cover; width: 100%; height: 200px; object-position: center;" class="card-img rounded" alt="${data.cropName}" />
                        <table class="table table-borderless">
                            ${tableData}
                        </table>
                    </div>
                </div>
            </div>
        `);
    });
}



function nextPage() {
    CropQuery.startAfter(lastVisible).limit(2)
        .get().then((querySnapshot) => {
            if (querySnapshot.size === 0) {
                document.getElementById('NextBt').disabled = true;
                swal("There is no data is available");
                return;
            }
            else {
                paginationIndex++;
                pagestatus++;
                $("#renderCropData").empty();            
                lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                querySnapshot.forEach((doc) => {
                    tempcoll.push({
                        id: doc.id,
                        ...doc.data()
                    });
                })
                orginalcollection[pagestatus] = tempcoll;
                console.log(orginalcollection, pagestatus);
                renderCropManagement(orginalcollection, pagestatus)
            }
        });
}



function clickToDeleteCrop(id) {
    console.log(id);
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this document",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("CropManagement").doc(id).delete()
            .then(function () {
                let subsWrapper = document.getElementById(`cropmanage-${id}`)
                subsWrapper.remove();
                swal("Successfull", "Document Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}

var CropDocumentId = '';

function clickToEditCrop(CropDocid) {
    CropDocumentId = CropDocid;
    console.log(CropDocumentId);
    refreshTheObject();
    OptionOfOrder = 'UPDATE';
    $("#updatecrop").modal('show');

    var Title = document.getElementById('updateCropTitle');
    var Preview = document.getElementById('updateCropPreview');


    firebase.firestore().collection('CropManagement').doc(CropDocid).get().then((doc) => {
        if (doc.exists) {

            Title.value = doc.data().cropName;
            Preview.src = doc.data().cropImage;
            CropManagementColl.id = CropDocumentId;
            Object.keys(doc.data()).forEach((key) => {
                CropManagementColl[key] = doc.data()[key];
            });

            renderDescriptions(ActiveFieldName);


        } else {
            console.log("No data founded")
        }
    }).catch((error) => {
        swal("Opps :-)", error.message, "warning")
    })
}



function clickToFilterCategoryUpd(categoryName, index) {
    CropManagementColl[ActiveFieldName] = document.getElementById('updatecropDescription').value;
    ActiveFieldName = CropFields[index].fieldName;
    ActiveOrginalValue = CropFields[index].marathi;
    renderDescriptions(ActiveFieldName, ActiveOrginalValue);

    CropFields.forEach((category, i) => {
        const element = document.getElementById(`category-${i}-upd`);
        if (i === index) {
            element.classList.add("bg-success", 'text-white');
            element.classList.remove("bg-light", 'text-dark');
        } else {
            element.classList.remove("bg-success", 'text-white');
            element.classList.add("bg-light", 'text-dark');
        }
    });
    // console.log(CropManagementColl);
}


function clickToUpdateTheCropManagement(btnid) {

    var Title = document.getElementById('updateCropTitle');
    var Preview = document.getElementById('updateCropPreview');

    $(`#${btnid}`).html('<i class="fas fa-spinner fa-spin fa-sm mx-1"></i> Updating..');

    let hasError = false;

    if (Title.value.trim() === '') {
        document.querySelector('.update-error-name').classList.remove('d-none');
        hasError = true;
        $(`#${btnid}`).html('Update');
    } else {
        document.querySelector('.update-error-name').classList.add('d-none');
    }

    if (Preview.src === ('' || 'https://static.thenounproject.com/png/1231030-200.png')) {
        document.querySelector('.update-error-image').classList.remove('d-none');
        hasError = true;
        $(`#${btnid}`).html('Update');
    } else {
        document.querySelector('.update-error-image').classList.add('d-none');
    }

    // If there's an error in title or image, stop execution
    if (hasError) {
        $(`#${btnid}`).html('Update');
        return;
    }

    if (!hasError) {
        CropManagementColl.cropName = Title.value.trim();
        CropManagementColl.cropImage = Preview.src;
        CropManagementColl.date = firebase.firestore.Timestamp.fromDate(new Date());

        CropManagementColl[ActiveFieldName] = document.getElementById('updatecropDescription').value;

        let allDescriptionsFilled = true;
        for (let key in CropManagementColl) {
            if (CropManagementColl.hasOwnProperty(key)) {
                if (CropManagementColl[key] === '' && key !== 'cropName' && key !== 'cropImage' && key !== 'date') {
                    allDescriptionsFilled = false;
                    $(`#${btnid}`).html('Update');
                    document.querySelector('.update-error-desc').classList.remove('d-none');
                    const NameOfKey = CropFields ? CropFields.map((name) => {
                        if (name.fieldName === key) {
                            console.log(name.marathi);
                            return name.marathi;
                        }
                    }).join('') : '';
                    document.querySelector('.update-error-desc').innerHTML = `Please fill up the description for ${NameOfKey}`;
                    return; // Stop execution if an empty description is found
                }
            }
        }


        if (allDescriptionsFilled) {
            document.querySelector('.update-error-desc').classList.add('d-none');
            // console.log(CropManagementColl);
            firebase.firestore().collection('CropManagement').doc(CropDocumentId).update(CropManagementColl).then(() => {
                swal("Successfully..!", "Data Updated Successfully..:-)", "success").then(() => {
                    $(`#${btnid}`).html('Update');
                    $("#updatecrop").modal('hide');
                    updatedCropCard(CropManagementColl);
                    OptionOfOrder = 'ADD';
                    Title.value = '';
                    document.getElementById('updatecropDescription').value = '';
                    Preview.src = 'https://static.thenounproject.com/png/1231030-200.png';
                    refreshTheObject();
                });
            }).catch((error) => {
                swal("Opps :-)", error.message, "warning")
            })

        }
    }
}


function updatedCropCard(data) {
    console.log(data)
    let tableData = '';

    Object.keys(data).forEach((key) => {

        if (key === 'id' || key === 'cropName' || key === 'cropImage' || key === 'date') {
            return;
        }
        
        if(key === 'aantarPik' || key === 'annadravya' || key === 'beejPrakriya'){
        const matchingField = CropFields.find(field => field.fieldName === key);
        const nameOfKey = matchingField ? matchingField.marathi : key;

        // Append the row to tableData
        tableData += `
            <tr>
                <th>${nameOfKey}</th>
                <td>
                    <div class="desc-drone" >${data[key]}</div>
                </td>
            </tr>
        `;
    }
    });

    // Append the card HTML to the renderCropData element
    $(`#cropmanage-${data.id}`).html(`
        <div class="card border-1 shadow-none rounded-0" style="width: 100%; height: 30rem;">
            <div>
                <button class="btn btn-sm m-1 btn-danger border-0 shadow-none" type="button" onclick="clickToDeleteCrop('${data.id}')" >
                    <i class="fas fa-trash fa-sm"></i> Delete
                </button>
                <button class="btn btn-sm m-1 btn-success border-0 shadow-none" type="button" onclick="clickToEditCrop('${data.id}')" >
                    <i class="fas fa-eye fa-sm"></i> Edit
                </button> 
                <button class="btn btn-sm m-1 btn-warning border-0 rounded-0 shadow-none" type="button" onclick="clickToAddPest('${data.id}')" >
                    Add Pest
                </button>
                <button class="btn btn-sm m-1 btn-primary border-0 rounded-0 shadow-none" type="button" onclick="clickToViewPest('${data.id}')" >
                    View Pest
                </button>
            </div>
            <div class="card-body">
                <h3 class="text-center text-drone-title">${data.cropName}</h3>
                <img src="${data.cropImage}" class="card-img rounded" alt="${data.cropName}" />
                <table class="table table-borderless">
                    ${tableData}
                </table>
            </div>
        </div>
    `);
}



function clickToAddPest(cropId){
    console.log(cropId);

    $("#Addpest").modal('show');
    
    firebase.firestore().collection('CropManagement').doc(cropId).get().then((doc) => {
        if (doc.exists) {

            document.getElementById('renderCropName').innerHTML = `Crop Name : <span class="text-success" >${doc.data().cropName}</span>`;

        } else {
            console.log("No data founded")
        }
    }).catch((error) => {
        swal("Opps :-)", error.message, "warning")
    })


    $("#AddPestCropData").on('click', function(){
        console.log($(this).html());
        var pestTitle = document.getElementById('pestTitle');
        var addprevention = document.getElementById('addprevention');
        var addpesticides = document.getElementById('addpesticides');
        var addpestpreview = document.getElementById('addpestpreview');

        if(
            pestTitle.value !== '' &&
            addprevention.value !== '' &&
            addpesticides.value !== '' &&
            addpestpreview.src !== (''||'https://static.thenounproject.com/png/1231030-200.png')
        ){

            $(this).html('<i class="fas fa-spinner fa-spin fa-sm"></i>');

            firebase.firestore().collection('CropManagement').doc(cropId).collection('PestManagment').add({
                pestImage : addpestpreview.src,
                pestName : pestTitle.value,
                pesticides : addpesticides.value,
                prevention : addprevention.value 
            }).then(()=>{
                swal("Successfully..!", "Pest added successfully..", "success").then(()=>{
                    $("#Addpest").modal('hide');
                    addpestpreview.src = 'https://static.thenounproject.com/png/1231030-200.png';
                    pestTitle.value = '';
                    addpesticides.value = '';
                    addprevention.value = '';
                    $(this).html('Create Pest');
                })
            })

        }else{
            if(addpestpreview.value === (''||'https://static.thenounproject.com/png/1231030-200.png')){
                document.querySelector('.add-pest-image').classList.remove('d-none');
            }else{
                document.querySelector('.add-pest-image').classList.add('d-none');
            }
            if(addpesticides.value === ''){
                document.querySelector('.add-pest-desc').classList.remove('d-none');
            }else{
                document.querySelector('.add-pest-desc').classList.add('d-none');
            }
            if(addprevention.value === ''){
                document.querySelector('.add-pest-prev').classList.remove('d-none');
            }else{
                document.querySelector('.add-pest-prev').classList.add('d-none');
            }
            if(pestTitle.value === ''){
                document.querySelector('.add-pest-name').classList.remove('d-none');
            }else{
                document.querySelector('.add-pest-name').classList.add('d-none');
            }
        }
    })

}

function clickToViewPest(cropId){
    console.log(cropId);
    localStorage.setItem("CropDocId", cropId);
    window.location.href = './view-pest.html';
}

